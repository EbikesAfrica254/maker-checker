package com.ebikes.makerchecker.services.decisions;

import java.util.List;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.ebikes.makerchecker.database.entities.Decision;
import com.ebikes.makerchecker.database.entities.FieldChange;
import com.ebikes.makerchecker.database.entities.Request;
import com.ebikes.makerchecker.database.repositories.DecisionRepository;
import com.ebikes.makerchecker.dtos.events.outgoing.MakerCheckerDecision;
import com.ebikes.makerchecker.dtos.responses.decisions.DecisionResponse;
import com.ebikes.makerchecker.enums.CheckerOutcome;
import com.ebikes.makerchecker.enums.ResponseCode;
import com.ebikes.makerchecker.exceptions.DuplicateResourceException;
import com.ebikes.makerchecker.exceptions.ResourceNotFoundException;
import com.ebikes.makerchecker.exceptions.ValidationException;
import com.ebikes.makerchecker.mappers.DecisionMapper;
import com.ebikes.makerchecker.publishers.DecisionPublisher;
import com.ebikes.makerchecker.services.notifications.NotificationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Service
@Slf4j
public class DecisionService {

  private final ApplicationEventPublisher applicationEventPublisher;
  private final DecisionMapper decisionMapper;
  private final DecisionPublisher decisionPublisher;
  private final DecisionRepository decisionRepository;
  private final NotificationService notificationService;

  @Transactional
  public void approve(Request request, String checkerId, String reason) {
    log.info("Approving request: id={}, checkerId={}", request.getId(), checkerId);

    validateNotSelfApproval(request, checkerId);
    requireNoExistingDecision(request.getId());

    Decision decision =
        Decision.builder()
            .checkerId(checkerId)
            .outcome(CheckerOutcome.APPROVED)
            .reason(reason)
            .request(request)
            .build();
    decisionRepository.save(decision);

    request.approve();

    String operation = extractOperation(request);
    List<FieldChange> changes = request.getChanges();
    MakerCheckerDecision event =
        decisionMapper.toDecisionEvent(
            request, decision, operation, changes, decision.getOutcome());
    decisionPublisher.publishDecision(event, request.getEntityType(), decision.getOutcome());

    applicationEventPublisher.publishEvent(new ApprovalEvent(request, checkerId));

    log.info("Request approved: id={}, checkerId={}", request.getId(), checkerId);
  }

  @Transactional
  public void reject(Request request, String checkerId, String reason) {
    log.info("Rejecting request: id={}, checkerId={}", request.getId(), checkerId);

    validateNotSelfApproval(request, checkerId);
    requireNoExistingDecision(request.getId());

    Decision decision =
        Decision.builder()
            .checkerId(checkerId)
            .outcome(CheckerOutcome.REJECTED)
            .reason(reason)
            .request(request)
            .build();
    decisionRepository.save(decision);

    request.reject();

    String operation = extractOperation(request);
    List<FieldChange> changes = request.getChanges();
    MakerCheckerDecision event =
        decisionMapper.toDecisionEvent(
            request, decision, operation, changes, decision.getOutcome());
    decisionPublisher.publishDecision(event, request.getEntityType(), decision.getOutcome());

    applicationEventPublisher.publishEvent(new RejectionEvent(request, checkerId, reason));

    log.info("Request rejected: id={}, checkerId={}", request.getId(), checkerId);
  }

  @Transactional
  public void cancel(Request request) {
    log.info("Cancelling request: id={}", request.getId());

    request.cancel();

    String operation = extractOperation(request);
    List<FieldChange> changes = request.getChanges();
    MakerCheckerDecision event =
        decisionMapper.toCancellationEvent(request, operation, changes, CheckerOutcome.CANCELLED);
    decisionPublisher.publishCancellation(event, request.getEntityType());

    log.info("Request cancelled: id={}", request.getId());
  }

  @Transactional(readOnly = true)
  public DecisionResponse findByRequestId(UUID requestId) {
    return decisionMapper.toResponse(requireByRequestId(requestId));
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onApproval(ApprovalEvent event) {
    notificationService.notifyApproved(event.request(), event.checkerId());
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onRejection(RejectionEvent event) {
    notificationService.notifyRejected(event.request(), event.checkerId(), event.reason());
  }

  public Decision requireByRequestId(UUID requestId) {
    return decisionRepository
        .findByRequestId(requestId)
        .orElseThrow(
            () ->
                new ResourceNotFoundException(
                    ResponseCode.RESOURCE_NOT_FOUND,
                    "Decision not found for request: " + requestId));
  }

  private String extractOperation(Request request) {
    Object operation = request.getOperationContext().get("operation");
    if (operation == null) {
      throw new IllegalStateException(
          "operationContext is missing required 'operation' key for serviceReference="
              + request.getServiceReference());
    }
    return operation.toString();
  }

  private void requireNoExistingDecision(UUID requestId) {
    if (decisionRepository.findByRequestId(requestId).isPresent()) {
      throw new DuplicateResourceException(
          ResponseCode.DUPLICATE_RESOURCE, "Decision already exists for request: " + requestId);
    }
  }

  private void validateNotSelfApproval(Request request, String checkerId) {
    if (request.getMakerId().equals(checkerId)) {
      log.warn(
          "Self-approval attempt: serviceReference={}, userId={}",
          request.getServiceReference(),
          checkerId);
      throw new ValidationException(
          ResponseCode.INVALID_ARGUMENTS,
          "Maker and checker cannot be the same user",
          "checkerId",
          checkerId);
    }
  }

  public record ApprovalEvent(Request request, String checkerId) {}

  public record RejectionEvent(Request request, String checkerId, String reason) {}
}
