package com.ebikes.makerchecker.mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.ebikes.makerchecker.database.entities.Decision;
import com.ebikes.makerchecker.database.entities.FieldChange;
import com.ebikes.makerchecker.database.entities.Request;
import com.ebikes.makerchecker.dtos.events.outgoing.MakerCheckerDecision;
import com.ebikes.makerchecker.dtos.responses.decisions.DecisionResponse;
import com.ebikes.makerchecker.enums.CheckerOutcome;

@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface DecisionMapper {

  DecisionResponse toResponse(Decision entity);

  @Mapping(target = "checkerId", source = "decision.checkerId")
  @Mapping(target = "decidedAt", source = "request.decidedAt")
  @Mapping(target = "entityId", source = "request.entityId")
  @Mapping(target = "entityType", source = "request.entityType")
  @Mapping(target = "operation", source = "operation")
  @Mapping(target = "originalChanges", source = "changes")
  @Mapping(target = "outcome", source = "outcome")
  @Mapping(target = "reason", source = "decision.reason")
  @Mapping(target = "serviceReference", source = "request.serviceReference")
  MakerCheckerDecision toDecisionEvent(
      Request request,
      Decision decision,
      String operation,
      List<FieldChange> changes,
      CheckerOutcome outcome);

  @Mapping(target = "checkerId", ignore = true)
  @Mapping(target = "decidedAt", source = "request.decidedAt")
  @Mapping(target = "entityId", source = "request.entityId")
  @Mapping(target = "entityType", source = "request.entityType")
  @Mapping(target = "operation", source = "operation")
  @Mapping(target = "originalChanges", source = "changes")
  @Mapping(target = "outcome", source = "outcome")
  @Mapping(target = "reason", ignore = true)
  @Mapping(target = "serviceReference", source = "request.serviceReference")
  MakerCheckerDecision toCancellationEvent(
      Request request, String operation, List<FieldChange> changes, CheckerOutcome outcome);
}
