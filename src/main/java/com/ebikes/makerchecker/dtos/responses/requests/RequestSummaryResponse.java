package com.ebikes.makerchecker.dtos.responses.requests;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

import com.ebikes.makerchecker.enums.RequestStatus;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RequestSummaryResponse(
    String branchId,
    OffsetDateTime createdAt,
    OffsetDateTime decidedAt,
    UUID entityId,
    String entityType,
    UUID id,
    String makerId,
    Map<String, Object> operationContext,
    String organizationId,
    String serviceReference,
    RequestStatus status,
    OffsetDateTime updatedAt)
    implements Serializable {}
