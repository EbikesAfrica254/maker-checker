package com.ebikes.makerchecker.dtos.events.outgoing;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.ebikes.makerchecker.dtos.internal.FieldChange;
import com.ebikes.makerchecker.enums.CheckerOutcome;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record MakerCheckerDecision(
    String checkerId,
    @NotNull OffsetDateTime decidedAt,
    @NotNull UUID entityId,
    @NotBlank String entityType,
    String operation,
    List<FieldChange> originalChanges,
    @NotNull CheckerOutcome outcome,
    String reason,
    @NotBlank String serviceReference)
    implements Serializable {

  public MakerCheckerDecision {
    originalChanges = originalChanges == null ? List.of() : List.copyOf(originalChanges);
  }
}
