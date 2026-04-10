package com.ebikes.makerchecker.publishers;

import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ebikes.makerchecker.dtos.events.outgoing.MakerCheckerDecision;
import com.ebikes.makerchecker.enums.CheckerOutcome;
import com.ebikes.makerchecker.services.events.OutboxService;
import com.ebikes.makerchecker.support.fixtures.MakerCheckerFixtures;
import com.ebikes.makerchecker.support.fixtures.RequestFixtures;

@DisplayName("DecisionPublisher")
@ExtendWith(MockitoExtension.class)
class DecisionPublisherTest {

  @Mock private OutboxService outboxService;

  private DecisionPublisher publisher;

  @BeforeEach
  void setUp() {
    publisher = new DecisionPublisher(outboxService);
  }

  @Nested
  @DisplayName("publishDecision")
  class PublishDecision {

    @Test
    @DisplayName("should publish approved decision with correct routing key")
    void shouldPublishApprovedDecision() {
      MakerCheckerDecision event =
          MakerCheckerFixtures.approved(
              java.util.UUID.randomUUID(), RequestFixtures.DEFAULT_ENTITY_TYPE, "CREATE");

      publisher.publishDecision(
          event, RequestFixtures.DEFAULT_ENTITY_TYPE, CheckerOutcome.APPROVED);

      verify(outboxService)
          .publish(
              RequestFixtures.DEFAULT_ENTITY_TYPE, event, "maker-checker.organization.approved");
    }

    @Test
    @DisplayName("should publish rejected decision with correct routing key")
    void shouldPublishRejectedDecision() {
      MakerCheckerDecision event =
          MakerCheckerFixtures.rejected(
              java.util.UUID.randomUUID(),
              RequestFixtures.DEFAULT_ENTITY_TYPE,
              "CREATE",
              "Bad data");

      publisher.publishDecision(
          event, RequestFixtures.DEFAULT_ENTITY_TYPE, CheckerOutcome.REJECTED);

      verify(outboxService)
          .publish(
              RequestFixtures.DEFAULT_ENTITY_TYPE, event, "maker-checker.organization.rejected");
    }
  }

  @Nested
  @DisplayName("publishCancellation")
  class PublishCancellation {

    @Test
    @DisplayName("should publish cancellation with correct routing key")
    void shouldPublishCancellation() {
      MakerCheckerDecision event =
          MakerCheckerFixtures.cancelled(
              java.util.UUID.randomUUID(), RequestFixtures.DEFAULT_ENTITY_TYPE, "CREATE");

      publisher.publishCancellation(event, RequestFixtures.DEFAULT_ENTITY_TYPE);

      verify(outboxService)
          .publish(
              RequestFixtures.DEFAULT_ENTITY_TYPE,
              event,
              "maker-checker.maker-checker.organization.cancelled");
    }
  }
}
