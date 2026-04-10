package com.ebikes.makerchecker.controllers;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ebikes.makerchecker.dtos.requests.filters.RequestFilter;
import com.ebikes.makerchecker.dtos.requests.requests.ApproveRequestRequest;
import com.ebikes.makerchecker.dtos.requests.requests.RejectRequestRequest;
import com.ebikes.makerchecker.dtos.responses.api.PaginatedResponse;
import com.ebikes.makerchecker.dtos.responses.api.SuccessResponse;
import com.ebikes.makerchecker.dtos.responses.decisions.DecisionResponse;
import com.ebikes.makerchecker.dtos.responses.fieldchanges.FieldChangeResponse;
import com.ebikes.makerchecker.dtos.responses.requests.RequestDetailResponse;
import com.ebikes.makerchecker.dtos.responses.requests.RequestSummaryResponse;
import com.ebikes.makerchecker.services.requests.RequestService;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RequestMapping("/requests")
@RestController
public class RequestController {

  private static final String CHECKER_ROLES =
      "hasAnyAuthority('BRANCH_CHECKER', 'ORGANIZATION_CHECKER', 'SYSTEM_ADMIN')";

  private static final String READER_ROLES =
      "hasAnyAuthority('BRANCH_ADMIN', 'ORGANIZATION_ADMIN', 'SYSTEM_ADMIN',"
          + " 'BRANCH_MAKER', 'ORGANIZATION_MAKER',"
          + " 'BRANCH_CHECKER', 'ORGANIZATION_CHECKER')";

  private final RequestService requestService;

  @PreAuthorize(CHECKER_ROLES)
  @PostMapping("/{id}/approve")
  public ResponseEntity<Void> approve(
      @PathVariable UUID id, @Valid @RequestBody ApproveRequestRequest request) {
    requestService.approve(id, request.reason());
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/{id}/cancel")
  public ResponseEntity<Void> cancel(@PathVariable UUID id) {
    requestService.cancel(id);
    return ResponseEntity.noContent().build();
  }

  @PreAuthorize(READER_ROLES)
  @GetMapping("/{id}/decision")
  public ResponseEntity<SuccessResponse<DecisionResponse>> getDecision(@PathVariable UUID id) {
    DecisionResponse response = requestService.getRequestDecision(id);
    return ResponseEntity.ok(SuccessResponse.of(response));
  }

  @PreAuthorize(READER_ROLES)
  @GetMapping("/{id}/details")
  public ResponseEntity<SuccessResponse<RequestDetailResponse>> getDetails(@PathVariable UUID id) {
    RequestDetailResponse details = requestService.getRequestDetails(id);
    return ResponseEntity.ok(SuccessResponse.of(details));
  }

  @PreAuthorize(READER_ROLES)
  @GetMapping("/{id}/field-changes")
  public ResponseEntity<SuccessResponse<List<FieldChangeResponse>>> getFieldChanges(
      @PathVariable UUID id) {
    List<FieldChangeResponse> changes = requestService.getRequestFieldChanges(id);
    return ResponseEntity.ok(SuccessResponse.of(changes));
  }

  @PreAuthorize(CHECKER_ROLES)
  @PostMapping("/{id}/reject")
  public ResponseEntity<Void> reject(
      @PathVariable UUID id, @Valid @RequestBody RejectRequestRequest request) {
    requestService.reject(id, request.reason());
    return ResponseEntity.noContent().build();
  }

  @PreAuthorize(READER_ROLES)
  @GetMapping
  public ResponseEntity<PaginatedResponse<RequestSummaryResponse>> search(
      @ModelAttribute RequestFilter filter) {
    PaginatedResponse<RequestSummaryResponse> requests = requestService.search(filter);
    return ResponseEntity.ok(requests);
  }
}
