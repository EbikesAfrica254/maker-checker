package com.ebikes.makerchecker.publishers;

import org.springframework.stereotype.Component;

import com.ebikes.makerchecker.constants.EventConstants.RoutingKeys;
import com.ebikes.makerchecker.constants.EventConstants.Source;
import com.ebikes.makerchecker.dtos.events.outgoing.MakerCheckerDecision;
import com.ebikes.makerchecker.enums.CheckerOutcome;
import com.ebikes.makerchecker.services.events.OutboxService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class DecisionPublisher {

  private final OutboxService outboxService;

  public void publishDecision(
      MakerCheckerDecision event, String entityType, CheckerOutcome outcome) {
    log.debug(
        "Publishing decision event: entityType={}, entityId={}, outcome={}",
        entityType,
        event.entityId(),
        outcome);

    outboxService.publish(
        entityType, event, RoutingKeys.decision(entityType, outcome.name().toLowerCase()));

    log.info(
        "Decision event queued: entityType={}, entityId={}, outcome={}",
        entityType,
        event.entityId(),
        outcome);
  }

  public void publishCancellation(MakerCheckerDecision event, String entityType) {
    log.debug(
        "Publishing cancellation event: entityType={}, entityId={}", entityType, event.entityId());

    outboxService.publish(
        entityType,
        event,
        RoutingKeys.decision(Source.HOST_SERVICE + "." + entityType.toLowerCase(), "cancelled"));

    log.info("Cancellation event queued: entityType={}, entityId={}", entityType, event.entityId());
  }
}
