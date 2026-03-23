package com.ebikes.makerchecker.mappers;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import org.mapstruct.Mapper;

import com.ebikes.makerchecker.database.entities.Decision;
import com.ebikes.makerchecker.database.entities.FieldChange;
import com.ebikes.makerchecker.database.entities.Request;
import com.ebikes.makerchecker.dtos.responses.decisions.DecisionResponse;
import com.ebikes.makerchecker.dtos.responses.fieldchanges.FieldChangeResponse;
import com.ebikes.makerchecker.dtos.responses.requests.RequestSummaryResponse;

@Mapper(componentModel = "spring")
public interface RequestMapper {

  DecisionResponse toDecisionResponse(Decision entity);

  FieldChangeResponse toFieldChangeResponse(FieldChange entity);

  RequestSummaryResponse toSummaryResponse(Request entity);

  default OffsetDateTime map(Instant instant) {
    return instant == null ? null : instant.atOffset(ZoneOffset.UTC);
  }
}
