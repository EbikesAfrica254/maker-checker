package com.ebikes.makerchecker.services;

import java.util.List;

import com.ebikes.makerchecker.enums.CheckerOutcome;
import org.springframework.stereotype.Component;

import com.ebikes.makerchecker.database.entities.Decision;
import com.ebikes.makerchecker.database.entities.Request;
import com.ebikes.makerchecker.dtos.events.outgoing.MakerCheckerDecision;
import com.ebikes.makerchecker.dtos.internal.FieldChange;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class DecisionBuilder {

  public MakerCheckerDecision toCancellationEvent(Request request) {
    return new MakerCheckerDecision(
        null,
        request.getDecidedAt().toInstant(),
        request.getEntityId(),
        request.getEntityType(),
        extractOperation(request),
        toFieldChanges(request.getChanges()),
            CheckerOutcome.REJECTED,
        null,
        request.getServiceReference());
  }

  public MakerCheckerDecision toDecisionEvent(Request request, Decision decision) {
    return new MakerCheckerDecision(
        decision.getCheckerId(),
        request.getDecidedAt().toInstant(),
        request.getEntityId(),
        request.getEntityType(),
        extractOperation(request),
        toFieldChanges(request.getChanges()),
        decision.getOutcome(),
        decision.getReason(),
        request.getServiceReference());
  }

  private String extractOperation(Request request) {
    Object operation = request.getOperationContext().get("operation");
    log.debug("operationContext: {}", request.getOperationContext());
    if (operation == null) {
      throw new IllegalStateException(
          "operationContext is missing required 'operation' key for serviceReference="
              + request.getServiceReference());
    }
    return operation.toString();
  }

  private FieldChange toFieldChangeDto(
      com.ebikes.makerchecker.database.entities.FieldChange entity) {
    return new FieldChange(
        entity.getFieldName(), entity.getFieldType(), entity.getNewValue(), entity.getOldValue());
  }

  private List<FieldChange> toFieldChanges(
      List<com.ebikes.makerchecker.database.entities.FieldChange> changes) {
    return changes.stream().map(this::toFieldChangeDto).toList();
  }
}
