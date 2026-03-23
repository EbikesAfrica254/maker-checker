package com.ebikes.makerchecker.controllers;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ebikes.makerchecker.database.entities.Decision;
import com.ebikes.makerchecker.database.entities.Request;
import com.ebikes.makerchecker.dtos.requests.filters.RequestFilter;
import com.ebikes.makerchecker.dtos.requests.requests.ApproveRequestRequest;
import com.ebikes.makerchecker.dtos.requests.requests.RejectRequestRequest;
import com.ebikes.makerchecker.dtos.responses.api.PaginatedResponse;
import com.ebikes.makerchecker.dtos.responses.api.SuccessResponse;
import com.ebikes.makerchecker.dtos.responses.decisions.DecisionResponse;
import com.ebikes.makerchecker.dtos.responses.fieldchanges.FieldChangeResponse;
import com.ebikes.makerchecker.dtos.responses.requests.RequestDetailResponse;
import com.ebikes.makerchecker.dtos.responses.requests.RequestSummaryResponse;
import com.ebikes.makerchecker.mappers.RequestMapper;
import com.ebikes.makerchecker.services.RequestService;
import com.ebikes.makerchecker.support.context.ExecutionContext;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RequestMapping("/requests")
@RestController
public class RequestController {

  private final RequestMapper requestMapper;
  private final RequestService requestService;

  @PostMapping("/{id}/approve")
  public ResponseEntity<Void> approve(
      @PathVariable UUID id, @Valid @RequestBody ApproveRequestRequest request) {
    requestService.approveRequest(id, ExecutionContext.getUserId(), request.reason());
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/{id}/cancel")
  public ResponseEntity<Void> cancel(@PathVariable UUID id) {
    requestService.cancelRequest(id, ExecutionContext.getUserId());
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/{id}/decision")
  public ResponseEntity<SuccessResponse<DecisionResponse>> getDecision(@PathVariable UUID id) {
    Optional<Decision> decision = requestService.getDecision(id);
    DecisionResponse response = decision.map(requestMapper::toDecisionResponse).orElse(null);
    return ResponseEntity.ok(SuccessResponse.of(response));
  }

  @GetMapping("/{id}/details")
  public ResponseEntity<SuccessResponse<RequestDetailResponse>> getDetails(@PathVariable UUID id) {
    RequestService.RequestDetails details = requestService.getDetails(id);

    RequestSummaryResponse requestResponse = requestMapper.toSummaryResponse(details.request());
    List<FieldChangeResponse> fieldChangeResponses =
        details.changes().stream().map(requestMapper::toFieldChangeResponse).toList();
    DecisionResponse decisionResponse =
        details.decision() != null ? requestMapper.toDecisionResponse(details.decision()) : null;

    return ResponseEntity.ok(
        SuccessResponse.of(
            new RequestDetailResponse(decisionResponse, fieldChangeResponses, requestResponse)));
  }

  @GetMapping("/{id}/field-changes")
  public ResponseEntity<SuccessResponse<List<FieldChangeResponse>>> getFieldChanges(
      @PathVariable UUID id) {
    List<FieldChangeResponse> responses =
        requestService.getFieldChanges(id).stream()
            .map(requestMapper::toFieldChangeResponse)
            .toList();
    return ResponseEntity.ok(SuccessResponse.of(responses));
  }

  @PostMapping("/{id}/reject")
  public ResponseEntity<Void> reject(
      @PathVariable UUID id, @Valid @RequestBody RejectRequestRequest request) {
    requestService.rejectRequest(id, ExecutionContext.getUserId(), request.reason());
    return ResponseEntity.noContent().build();
  }

  @GetMapping
  public ResponseEntity<PaginatedResponse<RequestSummaryResponse>> search(
      @ModelAttribute RequestFilter filter) {
    Page<Request> page = requestService.search(filter);
    Page<RequestSummaryResponse> responsePage = page.map(requestMapper::toSummaryResponse);
    return ResponseEntity.ok(PaginatedResponse.from("Requests retrieved", responsePage));
  }
}
