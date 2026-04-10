package com.ebikes.makerchecker.publishers;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ebikes.makerchecker.configurations.properties.NotificationProperties;
import com.ebikes.makerchecker.constants.EventConstants.RoutingKeys;
import com.ebikes.makerchecker.services.events.OutboxService;
import com.ebikes.makerchecker.support.fixtures.NotificationRequestFixtures;

@DisplayName("NotificationEventPublisher")
@ExtendWith(MockitoExtension.class)
class NotificationEventPublisherTest {

  @Mock private OutboxService outboxService;
  @Mock private NotificationProperties notificationProperties;

  private NotificationEventPublisher publisher;

  @BeforeEach
  void setUp() {
    publisher = new NotificationEventPublisher(outboxService, notificationProperties);
  }

  @Nested
  @DisplayName("publish")
  class Publish {

    @Test
    @DisplayName("should publish SSE notification to outbox when notifications enabled")
    void shouldPublishSseToOutboxWhenEnabled() {
      var request = NotificationRequestFixtures.sse();
      when(notificationProperties.isEnabled()).thenReturn(true);

      publisher.publish(request);

      verify(outboxService).publish(request.eventType(), request, RoutingKeys.NOTIFICATIONS_SSE);
    }

    @Test
    @DisplayName("should publish EMAIL notification to outbox when notifications enabled")
    void shouldPublishEmailToOutboxWhenEnabled() {
      var request = NotificationRequestFixtures.email();
      when(notificationProperties.isEnabled()).thenReturn(true);

      publisher.publish(request);

      verify(outboxService).publish(request.eventType(), request, RoutingKeys.NOTIFICATIONS_EMAIL);
    }

    @Test
    @DisplayName("should not publish to outbox when notifications disabled")
    void shouldNotPublishWhenDisabled() {
      var request = NotificationRequestFixtures.sse();
      when(notificationProperties.isEnabled()).thenReturn(false);

      publisher.publish(request);

      verifyNoInteractions(outboxService);
    }
  }
}
