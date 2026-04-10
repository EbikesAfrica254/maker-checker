package com.ebikes.makerchecker.mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.ebikes.makerchecker.database.entities.Decision;
import com.ebikes.makerchecker.database.entities.FieldChange;
import com.ebikes.makerchecker.database.entities.Request;
import com.ebikes.makerchecker.dtos.responses.requests.RequestDetailResponse;
import com.ebikes.makerchecker.dtos.responses.requests.RequestSummaryResponse;

@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
    uses = {DecisionMapper.class, FieldChangeMapper.class})
public interface RequestMapper {

  @Mapping(source = "decision", target = "decision")
  @Mapping(source = "changes", target = "fieldChanges")
  @Mapping(source = "request", target = "request")
  RequestDetailResponse toDetailResponse(
      List<FieldChange> changes, Decision decision, Request request);

  RequestSummaryResponse toSummaryResponse(Request request);
}
