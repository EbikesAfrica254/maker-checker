package com.ebikes.makerchecker.dtos.requests.filters;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.ebikes.makerchecker.enums.RequestStatus;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class RequestFilter extends BaseFilter {
  private OffsetDateTime createdAtFrom;
  private OffsetDateTime createdAtTo;
  private UUID entityId;
  private String entityType;
  private String makerId;
  private String organizationId;
  private OffsetDateTime updatedAtFrom;
  private OffsetDateTime updatedAtTo;
  private RequestStatus status;
}
