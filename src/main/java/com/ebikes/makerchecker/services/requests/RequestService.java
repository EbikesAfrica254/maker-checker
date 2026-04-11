package com.ebikes.makerchecker.services.requests;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ebikes.makerchecker.database.entities.Decision;
import com.ebikes.makerchecker.database.entities.FieldChange;
import com.ebikes.makerchecker.database.entities.Request;
import com.ebikes.makerchecker.database.repositories.RequestRepository;
import com.ebikes.makerchecker.database.specifications.RequestSpecifications;
import com.ebikes.makerchecker.dtos.events.incoming.MakerCheckerRequest;
import com.ebikes.makerchecker.dtos.requests.filters.RequestFilter;
import com.ebikes.makerchecker.dtos.responses.api.PaginatedResponse;
import com.ebikes.makerchecker.dtos.responses.decisions.DecisionResponse;
import com.ebikes.makerchecker.dtos.responses.fieldchanges.FieldChangeResponse;
import com.ebikes.makerchecker.dtos.responses.requests.RequestDetailResponse;
import com.ebikes.makerchecker.dtos.responses.requests.RequestSummaryResponse;
import com.ebikes.makerchecker.enums.ResponseCode;
import com.ebikes.makerchecker.exceptions.AuthorizationException;
import com.ebikes.makerchecker.exceptions.ResourceNotFoundException;
import com.ebikes.makerchecker.mappers.RequestMapper;
import com.ebikes.makerchecker.services.changes.FieldChangeService;
import com.ebikes.makerchecker.services.decisions.DecisionService;
import com.ebikes.makerchecker.support.context.ExecutionContext;
import com.ebikes.makerchecker.support.database.FilterUtilities;
import com.ebikes.makerchecker.support.security.RBACUtilities;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Service
@Slf4j
public class RequestService {

  private final DecisionService decisionService;
  private final FieldChangeService fieldChangeService;
  private final RequestMapper requestMapper;
  private final RequestRepository requestRepository;

  @Transactional
  public void approve(UUID id, String reason) {
    Request request = requireById(id);
    decisionService.approve(request, ExecutionContext.getUserId(), reason);
    requestRepository.save(request);
  }

  @Transactional
  public void cancel(UUID id) {
    Request request = requireById(id);
    validateCanCancel(request, ExecutionContext.getUserId());
    decisionService.cancel(request);
    requestRepository.save(request);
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
        Request.builder()
            .branchId(event.branchId())
            .entityId(event.entityId())
            .entityType(event.entityType())
            .makerId(event.makerId())
            .operationContext(event.operationContext())
            .organizationId(event.organizationId())
            .serviceReference(event.serviceReference())
            .build();

    event
        .changes()
        .forEach(
            dto ->
                request.addFieldChange(
                    FieldChange.builder()
                        .fieldName(dto.fieldName())
                        .fieldType(dto.fieldType())
                        .newValue(dto.newValue())
                        .oldValue(dto.oldValue())
                        .build()));

    Request saved = requestRepository.save(request);

    log.info(
        "Maker-checker request created: serviceReference={}, changesCount={}",
        saved.getServiceReference(),
        saved.getChanges().size());
  }

  public DecisionResponse getRequestDecision(UUID id) {
    return decisionService.findByRequestId(id);
  }

  @Transactional(readOnly = true)
  public RequestDetailResponse getRequestDetails(UUID id) {
    Request request = requireById(id);
    List<FieldChange> changes = List.copyOf(request.getChanges());
    Decision decision = decisionService.findDecisionByRequestId(id).orElse(null);
    return requestMapper.toDetailResponse(changes, decision, request);
  }

  @Transactional(readOnly = true)
  public List<FieldChangeResponse> getRequestFieldChanges(UUID id) {
    return fieldChangeService.toResponses(requireById(id).getChanges());
  }

  @Transactional
  public void reject(UUID id, String reason) {
    String checkerId = ExecutionContext.getUserId();
    Request request = requireById(id);
    decisionService.reject(request, checkerId, reason);
    requestRepository.save(request);
  }

  @Transactional(readOnly = true)
  public PaginatedResponse<RequestSummaryResponse> search(RequestFilter filter) {
    Specification<Request> spec = RequestSpecifications.buildSpecification(filter);
    Pageable pageable =
        FilterUtilities.buildPageable(filter, RequestSpecifications.ALLOWED_SORT_FIELDS);
    Page<Request> page = requestRepository.findAll(spec, pageable);
    return PaginatedResponse.from(
        "Maker-checker requests retrieved.", page.map(requestMapper::toSummaryResponse));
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

  private void validateCanCancel(Request request, String userId) {
    if (!(ExecutionContext.get() instanceof ExecutionContext.UserContext ctx)) {
      throw new AuthorizationException(
          ResponseCode.FORBIDDEN, "Requests are not accessible in system context");
    }

    boolean isSystemAdmin = RBACUtilities.hasSystemAdminRole(RBACUtilities.parseRoles(ctx.roles()));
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
}
