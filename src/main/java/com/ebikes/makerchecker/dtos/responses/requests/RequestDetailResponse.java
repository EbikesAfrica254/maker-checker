package com.ebikes.makerchecker.dtos.responses.requests;

import java.io.Serializable;
import java.util.List;

import com.ebikes.makerchecker.dtos.responses.decisions.DecisionResponse;
import com.ebikes.makerchecker.dtos.responses.fieldchanges.FieldChangeResponse;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RequestDetailResponse(
    DecisionResponse decision,
    List<FieldChangeResponse> fieldChanges,
    RequestSummaryResponse request)
    implements Serializable {

  public RequestDetailResponse {
    fieldChanges = List.copyOf(fieldChanges);
  }
}
