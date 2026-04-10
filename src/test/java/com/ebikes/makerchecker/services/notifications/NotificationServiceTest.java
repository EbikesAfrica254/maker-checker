package com.ebikes.makerchecker.services.notifications;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ebikes.makerchecker.database.entities.Request;
import com.ebikes.makerchecker.dtos.events.outgoing.NotificationRequest;
import com.ebikes.makerchecker.dtos.events.outgoing.SseRequest;
import com.ebikes.makerchecker.enums.ChannelType;
import com.ebikes.makerchecker.enums.NotificationCategory;
import com.ebikes.makerchecker.publishers.NotificationEventPublisher;
import com.ebikes.makerchecker.support.fixtures.RequestFixtures;

@DisplayName("NotificationService")
@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

  private static final String CHECKER_ID = "00000000-0000-0000-0000-000000000099";
  private static final String REJECTION_REASON = "Missing documents";

  @Mock private NotificationEventPublisher notificationEventPublisher;

  private NotificationService service;

  @BeforeEach
  void setUp() {
    service = new NotificationService(notificationEventPublisher);
  }

  @Nested
  @DisplayName("notifyApproved")
  class NotifyApproved {

    @Test
    @DisplayName("should publish SSE notification with correct fields")
    void shouldPublishCorrectNotification() {
      Request request = RequestFixtures.pending();

      service.notifyApproved(request, CHECKER_ID);

      NotificationRequest published = capturePublished();

      assertThat(published.channel()).isEqualTo(ChannelType.SSE);
      assertThat(published.category()).isEqualTo(NotificationCategory.OPERATIONAL);
      assertThat(published.recipient()).isEqualTo(request.getMakerId());
      assertThat(published.subjectUserId()).isEqualTo(CHECKER_ID);
      assertThat(published.organizationId()).isEqualTo(request.getOrganizationId());
      assertThat(published.serviceReference()).isEqualTo(request.getServiceReference());
      assertThat(published.variables()).containsEntry("title", "Request Approved");
      assertThat(published.variables())
          .containsEntry("priority", SseRequest.Priority.NORMAL.name());
    }
  }

  @Nested
  @DisplayName("notifyRejected")
  class NotifyRejected {

    @Test
    @DisplayName("should publish SSE notification with reason as message and HIGH priority")
    void shouldPublishCorrectNotification() {
      Request request = RequestFixtures.pending();

      service.notifyRejected(request, CHECKER_ID, REJECTION_REASON);

      NotificationRequest published = capturePublished();

      assertThat(published.channel()).isEqualTo(ChannelType.SSE);
      assertThat(published.category()).isEqualTo(NotificationCategory.OPERATIONAL);
      assertThat(published.recipient()).isEqualTo(request.getMakerId());
      assertThat(published.subjectUserId()).isEqualTo(CHECKER_ID);
      assertThat(published.variables()).containsEntry("title", "Request Rejected");
      assertThat(published.variables()).containsEntry("message", REJECTION_REASON);
      assertThat(published.variables()).containsEntry("priority", SseRequest.Priority.HIGH.name());
    }
  }

  private NotificationRequest capturePublished() {
    ArgumentCaptor<NotificationRequest> captor = forClass(NotificationRequest.class);
    verify(notificationEventPublisher).publish(captor.capture());
    return captor.getValue();
  }
}
