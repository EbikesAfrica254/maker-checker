package com.ebikes.makerchecker.dtos.requests.filters;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.validation.constraints.Size;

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

  @Size(max = 100) private String entityType;

  @Size(max = 255) private String makerId;

  private String organizationId;
  private OffsetDateTime updatedAtFrom;
  private OffsetDateTime updatedAtTo;
  private RequestStatus status;
}
