package com.ebikes.makerchecker.services;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ebikes.makerchecker.database.entities.Decision;
import com.ebikes.makerchecker.database.entities.FieldChange;
import com.ebikes.makerchecker.database.entities.Request;
import com.ebikes.makerchecker.database.repositories.DecisionRepository;
import com.ebikes.makerchecker.database.repositories.RequestRepository;
import com.ebikes.makerchecker.database.specifications.RequestSpecifications;
import com.ebikes.makerchecker.dtos.events.incoming.MakerCheckerRequest;
import com.ebikes.makerchecker.dtos.requests.filters.RequestFilter;
import com.ebikes.makerchecker.enums.CheckerOutcome;
import com.ebikes.makerchecker.enums.ResponseCode;
import com.ebikes.makerchecker.enums.UserRole;
import com.ebikes.makerchecker.exceptions.AuthorizationException;
import com.ebikes.makerchecker.exceptions.DuplicateResourceException;
import com.ebikes.makerchecker.exceptions.ResourceNotFoundException;
import com.ebikes.makerchecker.exceptions.ValidationException;
import com.ebikes.makerchecker.publishers.DecisionPublisher;
import com.ebikes.makerchecker.support.context.ExecutionContext;
import com.ebikes.makerchecker.support.database.FilterUtilities;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Service
@Slf4j
public class RequestService {

  private final DecisionPublisher decisionPublisher;
  private final DecisionRepository decisionRepository;
  private final RequestRepository requestRepository;

  @Transactional
  public void approveRequest(UUID id, String checkerId, String reason) {
    log.info("Approving maker-checker request: id={}, checkerId={}", id, checkerId);

    Request request = requireById(id);
    validateNotSelfApproval(request, checkerId);
    requireNoExistingDecision(id);

    Decision decision =
        Decision.builder()
            .checkerId(checkerId)
            .outcome(CheckerOutcome.APPROVED)
            .reason(reason)
            .request(request)
            .build();
    decisionRepository.save(decision);

    request.approve();
    requestRepository.save(request);

    decisionPublisher.publishDecision(request, decision);

    log.info("Maker-checker request approved: id={}, checkerId={}", id, checkerId);
  }

  @Transactional
  public void cancelRequest(UUID id, String userId) {
    log.info("Cancelling maker-checker request: id={}, userId={}", id, userId);

    Request request = requireById(id);
    validateCanCancel(request, userId);

    request.cancel();
    requestRepository.save(request);

    decisionPublisher.publishCancellation(request);

    log.info("Maker-checker request cancelled: id={}", id);
  }

  @Transactional
  public void create(MakerCheckerRequest event) {
    if (event.serviceReference() != null
        && requestRepository.findByServiceReference(event.serviceReference()).isPresent()) {
      log.debug(
          "Duplicate request received, skipping: serviceReference={}", event.serviceReference());
      return;
    }

    Request request =
        new Request(
            event.branchId(),
            event.entityId(),
            event.entityType(),
            event.makerId(),
            event.operationContext(),
            event.organizationId(),
            event.serviceReference());

    event
        .changes()
        .forEach(
            dto ->
                request.addFieldChange(
                    new FieldChange(
                        dto.fieldName(), dto.fieldType(), dto.newValue(), dto.oldValue())));

    Request saved = requestRepository.save(request);

    log.info(
        "Maker-checker request created: serviceReference={}, changesCount={}",
        saved.getServiceReference(),
        saved.getChanges().size());
  }

  @Transactional(readOnly = true)
  public Optional<Decision> getDecision(UUID id) {
    requireById(id);
    log.debug("Fetching decision for request: id={}", id);
    return decisionRepository.findByRequest_Id(id);
  }

  @Transactional(readOnly = true)
  public RequestDetails getDetails(UUID id) {
    Request request = requireById(id);
    List<FieldChange> changes = List.copyOf(request.getChanges());
    Optional<Decision> decision = decisionRepository.findByRequest_Id(id);
    return new RequestDetails(request, changes, decision.orElse(null));
  }

  public record RequestDetails(Request request, List<FieldChange> changes, Decision decision) {
    public RequestDetails {
      changes = List.copyOf(changes);
    }
  }

  @Transactional(readOnly = true)
  public List<FieldChange> getFieldChanges(UUID id) {
    log.debug("Fetching field changes for request: id={}", id);
    return requireById(id).getChanges();
  }

  @Transactional
  public void rejectRequest(UUID id, String checkerId, String reason) {
    log.info("Rejecting maker-checker request: id={}, checkerId={}", id, checkerId);

    if (reason == null || reason.isBlank()) {
      throw new ValidationException(
          ResponseCode.INVALID_ARGUMENTS, "Rejection reason is required", "reason", reason);
    }

    Request request = requireById(id);
    validateNotSelfApproval(request, checkerId);
    requireNoExistingDecision(id);

    Decision decision =
        Decision.builder()
            .checkerId(checkerId)
            .outcome(CheckerOutcome.REJECTED)
            .reason(reason)
            .request(request)
            .build();
    decisionRepository.save(decision);

    request.reject();
    requestRepository.save(request);

    decisionPublisher.publishDecision(request, decision);

    log.info("Maker-checker request rejected: id={}, checkerId={}", id, checkerId);
  }

  @Transactional(readOnly = true)
  public Page<Request> search(RequestFilter filter) {
    Specification<Request> spec = RequestSpecifications.buildSpecification(filter);
    Pageable pageable =
        FilterUtilities.buildPageable(filter, RequestSpecifications.ALLOWED_SORT_FIELDS);
    return requestRepository.findAll(spec, pageable);
  }

  private Request requireById(UUID id) {
    return requestRepository
        .findById(id)
        .orElseThrow(
            () ->
                new ResourceNotFoundException(
                    ResponseCode.RESOURCE_NOT_FOUND,
                    "Maker-checker request not found with id: " + id));
  }

  private void requireNoExistingDecision(UUID id) {
    if (decisionRepository.findByRequest_Id(id).isPresent()) {
      throw new DuplicateResourceException(
          ResponseCode.DUPLICATE_RESOURCE, "Decision already exists for request: " + id);
    }
  }

  private void validateCanCancel(Request request, String userId) {
    Set<String> roles = ExecutionContext.getRoles();
    boolean isSystemAdmin = roles.contains(UserRole.SYSTEM_ADMIN.name());
    boolean isMaker = request.getMakerId().equals(userId);

    if (!isSystemAdmin && !isMaker) {
      log.warn(
          "Unauthorized cancel attempt: serviceReference={}, userId={}, makerId={}",
          request.getServiceReference(),
          userId,
          request.getMakerId());
      throw new AuthorizationException(
          ResponseCode.FORBIDDEN, "Only the maker or SYSTEM_ADMIN can cancel this request");
    }
  }

  private void validateNotSelfApproval(Request request, String checkerId) {
    if (request.getMakerId().equals(checkerId)) {
      log.warn(
          "Self-approval attempt detected: serviceReference={}, userId={}",
          request.getServiceReference(),
          checkerId);
      throw new ValidationException(
          ResponseCode.INVALID_ARGUMENTS,
          "Maker and checker cannot be the same user",
          "checkerId",
          checkerId);
    }
  }
}
