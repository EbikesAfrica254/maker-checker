package com.ebikes.makerchecker.services.notifications;

import java.io.Serializable;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.ebikes.makerchecker.database.entities.Request;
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

  public void notifyApproved(Request request, String checkerId) {
    log.debug(
        "Sending approval SSE notification: serviceReference={}, makerId={}",
        request.getServiceReference(),
        request.getMakerId());
    notificationEventPublisher.publish(
        buildSseNotification(
            request,
            checkerId,
            "Request Approved",
            "Your request has been approved.",
            SseRequest.Priority.NORMAL));
  }

  public void notifyRejected(Request request, String checkerId, String reason) {
    log.debug(
        "Sending rejection SSE notification: serviceReference={}, makerId={}",
        request.getServiceReference(),
        request.getMakerId());
    notificationEventPublisher.publish(
        buildSseNotification(
            request, checkerId, "Request Rejected", reason, SseRequest.Priority.HIGH));
  }

  private NotificationRequest buildSseNotification(
      Request request,
      String subjectUserId,
      String title,
      String message,
      SseRequest.Priority priority) {

    Map<String, Serializable> variables =
        Map.of(
            "userId", request.getMakerId(),
            "type", EVENT_TYPE,
            "entityId", request.getEntityId().toString(),
            "reference", request.getServiceReference(),
            "title", title,
            "message", message,
            "priority", priority.name());

    return new NotificationRequest(
        request.getBranchId(),
        NotificationCategory.OPERATIONAL,
        ChannelType.SSE,
        EVENT_TYPE,
        request.getOrganizationId(),
        request.getMakerId(),
        request.getServiceReference(),
        subjectUserId,
        null,
        null,
        variables);
  }
}
