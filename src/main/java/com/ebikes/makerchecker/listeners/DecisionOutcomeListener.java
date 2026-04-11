package com.ebikes.makerchecker.listeners;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.ebikes.makerchecker.dtos.events.internal.ApprovalEvent;
import com.ebikes.makerchecker.dtos.events.internal.CancellationEvent;
import com.ebikes.makerchecker.dtos.events.internal.RejectionEvent;
import com.ebikes.makerchecker.enums.CheckerOutcome;
import com.ebikes.makerchecker.publishers.DecisionPublisher;
import com.ebikes.makerchecker.services.notifications.NotificationService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DecisionOutcomeListener {

  private final DecisionPublisher decisionPublisher;
  private final NotificationService notificationService;

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void onApproval(ApprovalEvent event) {
    decisionPublisher.publishDecision(
        event.decisionEvent(), event.entityType(), CheckerOutcome.APPROVED);
    notificationService.notifyApproved(event);
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void onRejection(RejectionEvent event) {
    decisionPublisher.publishDecision(
        event.decisionEvent(), event.entityType(), CheckerOutcome.REJECTED);
    notificationService.notifyRejected(event);
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void onCancellation(CancellationEvent event) {
    decisionPublisher.publishCancellation(event.decisionEvent(), event.entityType());
  }
}
