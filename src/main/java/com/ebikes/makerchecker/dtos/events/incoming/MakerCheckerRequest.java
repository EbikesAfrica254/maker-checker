package com.ebikes.makerchecker.dtos.events.incoming;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.ebikes.makerchecker.dtos.internal.FieldChange;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record MakerCheckerRequest(
    String branchId,
    List<FieldChange> changes,
    @NotNull UUID entityId,
    @NotBlank String entityType,
    String makerId,
    Map<String, Object> operationContext,
    @NotBlank String organizationId,
    OffsetDateTime requestedAt,
    @NotBlank String serviceReference)
    implements Serializable {

  public MakerCheckerRequest {
    changes = changes == null ? null : List.copyOf(changes);
    operationContext = operationContext == null ? null : Map.copyOf(operationContext);
  }
}
