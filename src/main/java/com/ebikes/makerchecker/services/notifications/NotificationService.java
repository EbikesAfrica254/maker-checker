package com.ebikes.makerchecker.services.notifications;

import java.io.Serializable;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.ebikes.makerchecker.dtos.events.internal.ApprovalEvent;
import com.ebikes.makerchecker.dtos.events.internal.RejectionEvent;
import com.ebikes.makerchecker.dtos.events.outgoing.NotificationRequest;
import com.ebikes.makerchecker.dtos.events.outgoing.SseRequest;
import com.ebikes.makerchecker.enums.ChannelType;
import com.ebikes.makerchecker.enums.NotificationCategory;
import com.ebikes.makerchecker.publishers.NotificationEventPublisher;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Service
@Slf4j
public class NotificationService {

  private static final String EVENT_TYPE = "maker-checker.request";

  private final NotificationEventPublisher notificationEventPublisher;

  public void notifyApproved(ApprovalEvent event) {
    notificationEventPublisher.publish(
        buildSseNotification(
            new SseNotificationContext(
                event.branchId(),
                event.organizationId(),
                event.makerId(),
                event.entityId().toString(),
                event.serviceReference(),
                event.checkerId(),
                "Request Approved",
                "",
                SseRequest.Priority.NORMAL)));
  }

  public void notifyRejected(RejectionEvent event) {
    notificationEventPublisher.publish(
        buildSseNotification(
            new SseNotificationContext(
                event.branchId(),
                event.organizationId(),
                event.makerId(),
                event.entityId().toString(),
                event.serviceReference(),
                event.checkerId(),
                "Request Rejected",
                event.reason(),
                SseRequest.Priority.HIGH)));
  }

  private NotificationRequest buildSseNotification(SseNotificationContext ctx) {
    Map<String, Serializable> variables =
        Map.of(
            "userId", ctx.makerId(),
            "type", EVENT_TYPE,
            "entityId", ctx.entityId(),
            "reference", ctx.serviceReference(),
            "title", ctx.title(),
            "message", ctx.message(),
            "priority", ctx.priority().name());
    return new NotificationRequest(
        ctx.branchId(),
        NotificationCategory.OPERATIONAL,
        ChannelType.SSE,
        EVENT_TYPE,
        ctx.organizationId(),
        ctx.makerId(),
        ctx.serviceReference(),
        ctx.subjectUserId(),
        null,
        null,
        variables);
  }

  private record SseNotificationContext(
      String branchId,
      String organizationId,
      String makerId,
      String entityId,
      String serviceReference,
      String subjectUserId,
      String title,
      String message,
      SseRequest.Priority priority) {}
}
