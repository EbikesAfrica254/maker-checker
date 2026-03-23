package com.ebikes.makerchecker.dtos.responses.decisions;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.UUID;

import com.ebikes.makerchecker.enums.CheckerOutcome;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record DecisionResponse(
    String checkerId, OffsetDateTime createdAt, UUID id, CheckerOutcome outcome, String reason)
    implements Serializable {}
