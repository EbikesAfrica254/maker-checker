package com.ebikes.makerchecker.publishers;

import org.springframework.stereotype.Component;

import com.ebikes.makerchecker.constants.EventConstants.EventSource;
import com.ebikes.makerchecker.constants.EventConstants.RoutingKeys;
import com.ebikes.makerchecker.database.entities.Decision;
import com.ebikes.makerchecker.database.entities.Request;
import com.ebikes.makerchecker.dtos.events.outgoing.MakerCheckerDecision;
import com.ebikes.makerchecker.services.DecisionBuilder;
import com.ebikes.makerchecker.services.events.OutboxService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class DecisionPublisher {

  private final DecisionBuilder decisionBuilder;
  private final OutboxService outboxService;

  public void publishDecision(Request request, Decision decision) {
    log.debug(
        "Publishing decision event: entityType={}, entityId={}, outcome={}",
        request.getEntityType(),
        request.getEntityId(),
        decision.getOutcome());

    MakerCheckerDecision event = decisionBuilder.toDecisionEvent(request, decision);

    outboxService.save(
        request.getEntityType(),
        event,
        RoutingKeys.decision(
            request.getEntityType().toLowerCase(), decision.getOutcome().name().toLowerCase()));

    log.info(
        "Decision event queued: entityType={}, entityId={}, outcome={}",
        request.getEntityType(),
        request.getEntityId(),
        decision.getOutcome());
  }

  public void publishCancellation(Request request) {
    log.debug(
        "Publishing cancellation event: entityType={}, entityId={}",
        request.getEntityType(),
        request.getEntityId());

    MakerCheckerDecision event = decisionBuilder.toCancellationEvent(request);

    outboxService.save(
        request.getEntityType(),
        event,
        RoutingKeys.decision(
            EventSource.HOST_SERVICE + "." + request.getEntityType().toLowerCase(), "cancelled"));

    log.info(
        "Cancellation event queued: entityType={}, entityId={}",
        request.getEntityType(),
        request.getEntityId());
  }
}
