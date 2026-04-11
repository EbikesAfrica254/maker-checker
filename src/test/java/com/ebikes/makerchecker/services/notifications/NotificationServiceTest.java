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

import com.ebikes.makerchecker.dtos.events.internal.ApprovalEvent;
import com.ebikes.makerchecker.dtos.events.internal.RejectionEvent;
import com.ebikes.makerchecker.dtos.events.outgoing.NotificationRequest;
import com.ebikes.makerchecker.dtos.events.outgoing.SseRequest;
import com.ebikes.makerchecker.enums.ChannelType;
import com.ebikes.makerchecker.enums.NotificationCategory;
import com.ebikes.makerchecker.publishers.NotificationEventPublisher;

@DisplayName("NotificationService")
@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

  private static final String MAKER_ID = "00000000-0000-0000-0000-000000000010";
  private static final String CHECKER_ID = "00000000-0000-0000-0000-000000000099";
  private static final String ORGANIZATION_ID = "00000000-0000-0000-0000-000000000020";
  private static final String BRANCH_ID = "00000000-0000-0000-0000-000000000030";
  private static final String SERVICE_REFERENCE = "maker-checker:ref-001";
  private static final String REJECTION_REASON = "Missing documents";
  private static final java.util.UUID ENTITY_ID =
      java.util.UUID.fromString("00000000-0000-0000-0000-000000000001");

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
      ApprovalEvent event =
          new ApprovalEvent(
              BRANCH_ID,
              ENTITY_ID,
              "ORGANIZATION",
              MAKER_ID,
              CHECKER_ID,
              ORGANIZATION_ID,
              SERVICE_REFERENCE,
              null);

      service.notifyApproved(event);

      NotificationRequest published = capturePublished();
      assertThat(published.channel()).isEqualTo(ChannelType.SSE);
      assertThat(published.category()).isEqualTo(NotificationCategory.OPERATIONAL);
      assertThat(published.recipient()).isEqualTo(MAKER_ID);
      assertThat(published.subjectUserId()).isEqualTo(CHECKER_ID);
      assertThat(published.organizationId()).isEqualTo(ORGANIZATION_ID);
      assertThat(published.serviceReference()).isEqualTo(SERVICE_REFERENCE);
      assertThat(published.variables())
          .containsEntry("title", "Request Approved")
          .containsEntry("entityId", ENTITY_ID.toString())
          .containsEntry("priority", SseRequest.Priority.NORMAL.name());
    }
  }

  @Nested
  @DisplayName("notifyRejected")
  class NotifyRejected {

    @Test
    @DisplayName("should publish SSE notification with reason as message and HIGH priority")
    void shouldPublishCorrectNotification() {
      RejectionEvent event =
          new RejectionEvent(
              BRANCH_ID,
              ENTITY_ID,
              "ORGANIZATION",
              MAKER_ID,
              CHECKER_ID,
              ORGANIZATION_ID,
              SERVICE_REFERENCE,
              REJECTION_REASON,
              null);

      service.notifyRejected(event);

      NotificationRequest published = capturePublished();
      assertThat(published.channel()).isEqualTo(ChannelType.SSE);
      assertThat(published.category()).isEqualTo(NotificationCategory.OPERATIONAL);
      assertThat(published.recipient()).isEqualTo(MAKER_ID);
      assertThat(published.subjectUserId()).isEqualTo(CHECKER_ID);
      assertThat(published.organizationId()).isEqualTo(ORGANIZATION_ID);
      assertThat(published.serviceReference()).isEqualTo(SERVICE_REFERENCE);
      assertThat(published.variables())
          .containsEntry("title", "Request Rejected")
          .containsEntry("message", REJECTION_REASON)
          .containsEntry("entityId", ENTITY_ID.toString())
          .containsEntry("priority", SseRequest.Priority.HIGH.name());
    }
  }

  private NotificationRequest capturePublished() {
    ArgumentCaptor<NotificationRequest> captor = forClass(NotificationRequest.class);
    verify(notificationEventPublisher).publish(captor.capture());
    return captor.getValue();
  }
}
