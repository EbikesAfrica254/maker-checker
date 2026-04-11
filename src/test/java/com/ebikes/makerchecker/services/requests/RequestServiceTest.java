package com.ebikes.makerchecker.services.requests;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import com.ebikes.makerchecker.database.entities.Request;
import com.ebikes.makerchecker.database.repositories.RequestRepository;
import com.ebikes.makerchecker.dtos.events.incoming.MakerCheckerRequest;
import com.ebikes.makerchecker.dtos.requests.filters.RequestFilter;
import com.ebikes.makerchecker.dtos.responses.api.PaginatedResponse;
import com.ebikes.makerchecker.dtos.responses.decisions.DecisionResponse;
import com.ebikes.makerchecker.dtos.responses.fieldchanges.FieldChangeResponse;
import com.ebikes.makerchecker.dtos.responses.requests.RequestDetailResponse;
import com.ebikes.makerchecker.dtos.responses.requests.RequestSummaryResponse;
import com.ebikes.makerchecker.enums.CheckerOutcome;
import com.ebikes.makerchecker.enums.FieldType;
import com.ebikes.makerchecker.enums.RequestStatus;
import com.ebikes.makerchecker.enums.UserRole;
import com.ebikes.makerchecker.exceptions.AuthorizationException;
import com.ebikes.makerchecker.exceptions.ResourceNotFoundException;
import com.ebikes.makerchecker.mappers.RequestMapper;
import com.ebikes.makerchecker.services.changes.FieldChangeService;
import com.ebikes.makerchecker.services.decisions.DecisionService;
import com.ebikes.makerchecker.support.context.ExecutionContext;
import com.ebikes.makerchecker.support.fixtures.DecisionFixtures;
import com.ebikes.makerchecker.support.fixtures.MakerCheckerFixtures;
import com.ebikes.makerchecker.support.fixtures.RequestFixtures;
import com.ebikes.makerchecker.support.fixtures.SecurityFixtures;

@DisplayName("RequestService")
@ExtendWith(MockitoExtension.class)
class RequestServiceTest {

  @Mock private DecisionService decisionService;
  @Mock private FieldChangeService fieldChangeService;
  @Mock private RequestMapper requestMapper;
  @Mock private RequestRepository requestRepository;

  private RequestService service;

  @BeforeEach
  void setUp() {
    service =
        new RequestService(decisionService, fieldChangeService, requestMapper, requestRepository);
    ExecutionContext.set(
        SecurityFixtures.TEST_USER_ID,
        SecurityFixtures.TEST_ORGANIZATION_ID,
        null,
        SecurityFixtures.TEST_EMAIL,
        Set.of(),
        SecurityFixtures.TEST_PHONE_NUMBER,
        Set.of());
  }

  @AfterEach
  void tearDown() {
    ExecutionContext.clear();
  }

  @Nested
  @DisplayName("approve")
  class Approve {

    @Test
    @DisplayName("should load request, delegate to DecisionService and save")
    void shouldDelegateAndSave() {
      Request request = RequestFixtures.pending();
      UUID id = request.getId();

      when(requestRepository.findById(id)).thenReturn(Optional.of(request));

      service.approve(id, "Looks good");

      verify(decisionService).approve(request, SecurityFixtures.TEST_USER_ID, "Looks good");
      verify(requestRepository).save(request);
    }

    @Test
    @DisplayName("should throw ResourceNotFoundException when request absent")
    void shouldThrowWhenRequestNotFound() {
      UUID id = UUID.randomUUID();
      when(requestRepository.findById(id)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> service.approve(id, "reason"))
          .isInstanceOf(ResourceNotFoundException.class);

      verify(decisionService, never()).approve(any(), any(), any());
    }
  }

  @Nested
  @DisplayName("reject")
  class Reject {

    @Test
    @DisplayName("should load request, delegate to DecisionService and save")
    void shouldDelegateAndSave() {
      Request request = RequestFixtures.pending();
      UUID id = request.getId();

      when(requestRepository.findById(id)).thenReturn(Optional.of(request));

      service.reject(id, "Missing docs");

      verify(decisionService).reject(request, SecurityFixtures.TEST_USER_ID, "Missing docs");
      verify(requestRepository).save(request);
    }

    @Test
    @DisplayName("should throw ResourceNotFoundException when request absent")
    void shouldThrowWhenRequestNotFound() {
      UUID id = UUID.randomUUID();
      when(requestRepository.findById(id)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> service.reject(id, "reason"))
          .isInstanceOf(ResourceNotFoundException.class);

      verify(decisionService, never()).reject(any(), any(), any());
    }
  }

  @Nested
  @DisplayName("cancel")
  class Cancel {

    @Test
    @DisplayName("should succeed when user is the maker")
    void shouldSucceedForMaker() {
      Request request = RequestFixtures.pending(SecurityFixtures.TEST_USER_ID);
      UUID id = request.getId();

      when(requestRepository.findById(id)).thenReturn(Optional.of(request));

      service.cancel(id);

      verify(decisionService).cancel(request);
      verify(requestRepository).save(request);
    }

    @Test
    @DisplayName("should succeed when user is SYSTEM_ADMIN")
    void shouldSucceedForSystemAdmin() {
      ExecutionContext.clear();
      ExecutionContext.set(
          SecurityFixtures.TEST_USER_ID,
          SecurityFixtures.TEST_ORGANIZATION_ID,
          null,
          SecurityFixtures.TEST_EMAIL,
          Set.of(),
          SecurityFixtures.TEST_PHONE_NUMBER,
          Set.of(UserRole.SYSTEM_ADMIN.name()));

      Request request = RequestFixtures.pending("some-other-maker-id");
      UUID id = request.getId();

      when(requestRepository.findById(id)).thenReturn(Optional.of(request));

      service.cancel(id);

      verify(decisionService).cancel(request);
      verify(requestRepository).save(request);
    }

    @Test
    @DisplayName("should throw AuthorizationException when user is not maker or SYSTEM_ADMIN")
    void shouldThrowWhenUnauthorized() {
      Request request = RequestFixtures.pending("some-other-maker-id");
      UUID id = request.getId();

      when(requestRepository.findById(id)).thenReturn(Optional.of(request));

      assertThatThrownBy(() -> service.cancel(id)).isInstanceOf(AuthorizationException.class);

      verify(decisionService, never()).cancel(any());
      verify(requestRepository, never()).save(any());
    }

    @Test
    @DisplayName("should throw IllegalStateException in system context")
    void shouldThrowInSystemContext() {
      ExecutionContext.clear();
      ExecutionContext.setSystem();

      Request request = RequestFixtures.pending();
      UUID id = request.getId();

      when(requestRepository.findById(id)).thenReturn(Optional.of(request));

      assertThatThrownBy(() -> service.cancel(id)).isInstanceOf(IllegalStateException.class);

      verify(decisionService, never()).cancel(any());
    }

    @Test
    @DisplayName("should throw ResourceNotFoundException when request absent")
    void shouldThrowWhenRequestNotFound() {
      UUID id = UUID.randomUUID();
      when(requestRepository.findById(id)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> service.cancel(id)).isInstanceOf(ResourceNotFoundException.class);

      verify(decisionService, never()).cancel(any());
    }
  }

  @Nested
  @DisplayName("create")
  class Create {

    @Test
    @DisplayName("should persist request with mapped field changes")
    void shouldPersistRequestWithFieldChanges() {
      com.ebikes.makerchecker.dtos.internal.FieldChange change =
          MakerCheckerFixtures.fieldChange("status", FieldType.ENUM, "ACTIVE", null);
      MakerCheckerRequest event = MakerCheckerFixtures.requestWithChanges(List.of(change));

      when(requestRepository.findByServiceReference(event.serviceReference()))
          .thenReturn(Optional.empty());
      when(requestRepository.save(any(Request.class))).thenAnswer(inv -> inv.getArgument(0));

      service.create(event);

      ArgumentCaptor<Request> captor = ArgumentCaptor.forClass(Request.class);
      verify(requestRepository).save(captor.capture());

      Request saved = captor.getValue();
      assertThat(saved.getEntityType()).isEqualTo(event.entityType());
      assertThat(saved.getMakerId()).isEqualTo(event.makerId());
      assertThat(saved.getOrganizationId()).isEqualTo(event.organizationId());
      assertThat(saved.getChanges()).hasSize(1);
      assertThat(saved.getChanges().getFirst().getFieldName()).isEqualTo("status");
    }

    @Test
    @DisplayName("should skip when serviceReference already exists")
    void shouldSkipDuplicateServiceReference() {
      MakerCheckerRequest event = MakerCheckerFixtures.request();
      Request existing = RequestFixtures.pending();

      when(requestRepository.findByServiceReference(event.serviceReference()))
          .thenReturn(Optional.of(existing));

      service.create(event);

      verify(requestRepository, never()).save(any());
    }
  }

  @Nested
  @DisplayName("getRequestDecision")
  class GetRequestDecision {

    @Test
    @DisplayName("should delegate to DecisionService")
    void shouldDelegate() {
      UUID id = UUID.randomUUID();
      DecisionResponse response =
          new DecisionResponse(
              SecurityFixtures.TEST_USER_ID, null, id, CheckerOutcome.APPROVED, null);

      when(decisionService.findByRequestId(id)).thenReturn(response);

      DecisionResponse result = service.getRequestDecision(id);

      assertThat(result).isEqualTo(response);
    }
  }

  @Nested
  @DisplayName("getRequestDetails")
  class GetRequestDetails {

    @Test
    @DisplayName("should return mapped detail response")
    void shouldReturnMappedResponse() {
      Request request = RequestFixtures.pending();
      UUID id = request.getId();
      var decision = DecisionFixtures.approved(request);
      RequestDetailResponse expected = new RequestDetailResponse(null, List.of(), null);

      when(requestRepository.findById(id)).thenReturn(Optional.of(request));
      when(decisionService.findDecisionByRequestId(id)).thenReturn(Optional.of(decision));
      when(requestMapper.toDetailResponse(any(), any(), any())).thenReturn(expected);

      RequestDetailResponse result = service.getRequestDetails(id);

      assertThat(result).isEqualTo(expected);
    }

    @Test
    @DisplayName("should throw ResourceNotFoundException when request absent")
    void shouldThrowWhenRequestNotFound() {
      UUID id = UUID.randomUUID();
      when(requestRepository.findById(id)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> service.getRequestDetails(id))
          .isInstanceOf(ResourceNotFoundException.class);
    }
  }

  @Nested
  @DisplayName("getRequestFieldChanges")
  class GetRequestFieldChanges {

    @Test
    @DisplayName("should return mapped field change responses")
    void shouldReturnResponses() {
      Request request = RequestFixtures.pending();
      UUID id = request.getId();
      List<FieldChangeResponse> expected = List.of();

      when(requestRepository.findById(id)).thenReturn(Optional.of(request));
      when(fieldChangeService.toResponses(request.getChanges())).thenReturn(expected);

      List<FieldChangeResponse> result = service.getRequestFieldChanges(id);

      assertThat(result).isEqualTo(expected);
    }
  }

  @Nested
  @DisplayName("search")
  class Search {

    @Test
    @DisplayName("should return paginated response")
    @SuppressWarnings("unchecked")
    void shouldReturnPaginatedResponse() {
      RequestFilter filter = new RequestFilter();
      Request request = RequestFixtures.pending();
      RequestSummaryResponse summary =
          new RequestSummaryResponse(
              null,
              null,
              null,
              request.getEntityId(),
              request.getEntityType(),
              null,
              request.getMakerId(),
              null,
              request.getOrganizationId(),
              null,
              RequestStatus.PENDING,
              null);

      when(requestRepository.findAll(any(Specification.class), any(Pageable.class)))
          .thenReturn(new PageImpl<>(List.of(request)));
      when(requestMapper.toSummaryResponse(request)).thenReturn(summary);

      PaginatedResponse<RequestSummaryResponse> result = service.search(filter);

      assertThat(result.data()).hasSize(1);
      assertThat(result.data().getFirst()).isEqualTo(summary);
    }
  }
}
