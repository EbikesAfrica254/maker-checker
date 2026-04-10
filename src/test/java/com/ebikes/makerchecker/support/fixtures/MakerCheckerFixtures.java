package com.ebikes.makerchecker.support.fixtures;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.ebikes.makerchecker.dtos.events.incoming.MakerCheckerRequest;
import com.ebikes.makerchecker.dtos.events.outgoing.MakerCheckerDecision;
import com.ebikes.makerchecker.dtos.internal.FieldChange;
import com.ebikes.makerchecker.enums.CheckerOutcome;
import com.ebikes.makerchecker.enums.FieldType;

public final class MakerCheckerFixtures {

  private MakerCheckerFixtures() {}

  public static MakerCheckerDecision approved(
      UUID entityId, String entityType, String operation, List<FieldChange> changes) {
    return decision(entityId, entityType, operation, changes, CheckerOutcome.APPROVED, null);
  }

  public static MakerCheckerDecision approved(UUID entityId, String entityType, String operation) {
    return approved(entityId, entityType, operation, List.of());
  }

  public static MakerCheckerDecision cancelled(UUID entityId, String entityType, String operation) {
    return decision(
            entityId, entityType, operation, List.of(), CheckerOutcome.CANCELLED, null);
  }

  public static com.ebikes.makerchecker.dtos.internal.FieldChange fieldChange(
      String fieldName, FieldType fieldType, String newValue, String oldValue) {
    return new com.ebikes.makerchecker.dtos.internal.FieldChange(
        fieldName, fieldType, newValue, oldValue);
  }

  public static MakerCheckerDecision rejected(
      UUID entityId, String entityType, String operation, String reason) {
    return decision(
            entityId, entityType, operation, List.of(), CheckerOutcome.REJECTED, reason);
  }

  public static MakerCheckerRequest request(String organizationId, String makerId) {
    return new MakerCheckerRequest(
        null,
        List.of(),
        UUID.randomUUID(),
        RequestFixtures.DEFAULT_ENTITY_TYPE,
        makerId,
        Map.of("operation", "CREATE"),
        organizationId,
        OffsetDateTime.now(),
        UUID.randomUUID().toString());
  }

  public static MakerCheckerRequest request() {
    return request(RequestFixtures.DEFAULT_ORGANIZATION_ID, RequestFixtures.DEFAULT_MAKER_ID);
  }

  public static MakerCheckerRequest requestWithChanges(List<FieldChange> changes) {
    return new MakerCheckerRequest(
        null,
        changes,
        UUID.randomUUID(),
        RequestFixtures.DEFAULT_ENTITY_TYPE,
        RequestFixtures.DEFAULT_MAKER_ID,
        Map.of("operation", "UPDATE"),
        RequestFixtures.DEFAULT_ORGANIZATION_ID,
        OffsetDateTime.now(),
        UUID.randomUUID().toString());
  }

  private static MakerCheckerDecision decision(
      UUID entityId,
      String entityType,
      String operation,
      List<FieldChange> changes,
      CheckerOutcome outcome,
      String reason) {
    return new MakerCheckerDecision(
            null,
        OffsetDateTime.now(),
        entityId,
        entityType,
        operation,
        changes,
        outcome,
        reason,
        UUID.randomUUID().toString());
  }
}
