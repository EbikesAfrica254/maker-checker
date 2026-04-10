package com.ebikes.makerchecker.services.decisions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import com.ebikes.makerchecker.database.entities.Decision;
import com.ebikes.makerchecker.database.entities.Request;
import com.ebikes.makerchecker.database.repositories.DecisionRepository;
import com.ebikes.makerchecker.dtos.events.outgoing.MakerCheckerDecision;
import com.ebikes.makerchecker.dtos.responses.decisions.DecisionResponse;
import com.ebikes.makerchecker.enums.CheckerOutcome;
import com.ebikes.makerchecker.enums.RequestStatus;
import com.ebikes.makerchecker.exceptions.DuplicateResourceException;
import com.ebikes.makerchecker.exceptions.ResourceNotFoundException;
import com.ebikes.makerchecker.exceptions.ValidationException;
import com.ebikes.makerchecker.mappers.DecisionMapper;
import com.ebikes.makerchecker.publishers.DecisionPublisher;
import com.ebikes.makerchecker.services.notifications.NotificationService;
import com.ebikes.makerchecker.support.fixtures.DecisionFixtures;
import com.ebikes.makerchecker.support.fixtures.MakerCheckerFixtures;
import com.ebikes.makerchecker.support.fixtures.RequestFixtures;

@DisplayName("DecisionService")
@ExtendWith(MockitoExtension.class)
class DecisionServiceTest {

  private static final String CHECKER_ID = "00000000-0000-0000-0000-000000000099";
  private static final String REASON = "Looks correct";

  @Mock private ApplicationEventPublisher applicationEventPublisher;
  @Mock private DecisionMapper decisionMapper;
  @Mock private DecisionPublisher decisionPublisher;
  @Mock private DecisionRepository decisionRepository;
  @Mock private NotificationService notificationService;

  private DecisionService service;

  @BeforeEach
  void setUp() {
    service =
        new DecisionService(
            applicationEventPublisher,
            decisionMapper,
            decisionPublisher,
            decisionRepository,
            notificationService);
  }

  @Nested
  @DisplayName("approve")
  class Approve {

    @Test
    @DisplayName("should save decision, transition request to APPROVED and publish event")
    void shouldSaveDecisionAndPublishEvent() {
      Request request = RequestFixtures.pending();
      MakerCheckerDecision event =
          MakerCheckerFixtures.approved(
              request.getEntityId(), RequestFixtures.DEFAULT_ENTITY_TYPE, "CREATE");

      when(decisionRepository.findByRequestId(request.getId())).thenReturn(Optional.empty());
      when(decisionMapper.toDecisionEvent(any(), any(), any(), any(), any())).thenReturn(event);

      service.approve(request, CHECKER_ID, REASON);

      verify(decisionRepository).save(any(Decision.class));
      assertThat(request.getStatus()).isEqualTo(RequestStatus.APPROVED);
      verify(decisionPublisher)
          .publishDecision(event, request.getEntityType(), CheckerOutcome.APPROVED);
      verify(applicationEventPublisher).publishEvent(any(DecisionService.ApprovalEvent.class));
    }

    @Test
    @DisplayName("should throw ValidationException on self-approval")
    void shouldThrowOnSelfApproval() {
      Request request = RequestFixtures.pending(CHECKER_ID);

      assertThatThrownBy(() -> service.approve(request, CHECKER_ID, REASON))
          .isInstanceOf(ValidationException.class);

      verifyNoInteractions(decisionRepository, decisionPublisher, applicationEventPublisher);
    }

    @Test
    @DisplayName("should throw DuplicateResourceException when decision already exists")
    void shouldThrowWhenDecisionAlreadyExists() {
      Request request = RequestFixtures.pending();
      Decision existing = DecisionFixtures.approved(request);

      when(decisionRepository.findByRequestId(request.getId())).thenReturn(Optional.of(existing));

      assertThatThrownBy(() -> service.approve(request, CHECKER_ID, REASON))
          .isInstanceOf(DuplicateResourceException.class);

      verify(decisionRepository, never()).save(any());
      verifyNoInteractions(decisionPublisher, applicationEventPublisher);
    }
  }

  @Nested
  @DisplayName("reject")
  class Reject {

    @Test
    @DisplayName("should save decision, transition request to REJECTED and publish event")
    void shouldSaveDecisionAndPublishEvent() {
      Request request = RequestFixtures.pending();
      MakerCheckerDecision event =
          MakerCheckerFixtures.rejected(
              request.getEntityId(), RequestFixtures.DEFAULT_ENTITY_TYPE, "CREATE", REASON);

      when(decisionRepository.findByRequestId(request.getId())).thenReturn(Optional.empty());
      when(decisionMapper.toDecisionEvent(any(), any(), any(), any(), any())).thenReturn(event);

      service.reject(request, CHECKER_ID, REASON);

      verify(decisionRepository).save(any(Decision.class));
      assertThat(request.getStatus()).isEqualTo(RequestStatus.REJECTED);
      verify(decisionPublisher)
          .publishDecision(event, request.getEntityType(), CheckerOutcome.REJECTED);
      verify(applicationEventPublisher).publishEvent(any(DecisionService.RejectionEvent.class));
    }

    @Test
    @DisplayName("should throw ValidationException on self-rejection")
    void shouldThrowOnSelfRejection() {
      Request request = RequestFixtures.pending(CHECKER_ID);

      assertThatThrownBy(() -> service.reject(request, CHECKER_ID, REASON))
          .isInstanceOf(ValidationException.class);

      verifyNoInteractions(decisionRepository, decisionPublisher, applicationEventPublisher);
    }

    @Test
    @DisplayName("should throw DuplicateResourceException when decision already exists")
    void shouldThrowWhenDecisionAlreadyExists() {
      Request request = RequestFixtures.pending();
      Decision existing = DecisionFixtures.approved(request);

      when(decisionRepository.findByRequestId(request.getId())).thenReturn(Optional.of(existing));

      assertThatThrownBy(() -> service.reject(request, CHECKER_ID, REASON))
          .isInstanceOf(DuplicateResourceException.class);

      verify(decisionRepository, never()).save(any());
      verifyNoInteractions(decisionPublisher, applicationEventPublisher);
    }
  }

  @Nested
  @DisplayName("cancel")
  class Cancel {

    @Test
    @DisplayName("should transition request to CANCELLED and publish cancellation event")
    void shouldTransitionAndPublishCancellation() {
      Request request = RequestFixtures.pending();
      MakerCheckerDecision event =
          MakerCheckerFixtures.cancelled(
              request.getEntityId(), RequestFixtures.DEFAULT_ENTITY_TYPE, "CREATE");

      when(decisionMapper.toCancellationEvent(any(), any(), any(), any())).thenReturn(event);

      service.cancel(request);

      assertThat(request.getStatus()).isEqualTo(RequestStatus.CANCELLED);
      verify(decisionPublisher).publishCancellation(event, request.getEntityType());
      verifyNoInteractions(decisionRepository, applicationEventPublisher);
    }
  }

  @Nested
  @DisplayName("findByRequestId")
  class FindByRequestId {

    @Test
    @DisplayName("should return mapped response when decision exists")
    void shouldReturnMappedResponse() {
      Request request = RequestFixtures.pending();
      Decision decision = DecisionFixtures.approved(request);
      DecisionResponse response =
          new DecisionResponse(CHECKER_ID, null, null, CheckerOutcome.APPROVED, REASON);

      when(decisionRepository.findByRequestId(request.getId())).thenReturn(Optional.of(decision));
      when(decisionMapper.toResponse(decision)).thenReturn(response);

      DecisionResponse result = service.findByRequestId(request.getId());

      assertThat(result).isEqualTo(response);
    }

    @Test
    @DisplayName("should throw ResourceNotFoundException when decision absent")
    void shouldThrowWhenAbsent() {
      UUID requestId = UUID.randomUUID();

      when(decisionRepository.findByRequestId(requestId)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> service.findByRequestId(requestId))
          .isInstanceOf(ResourceNotFoundException.class);
    }
  }
}
