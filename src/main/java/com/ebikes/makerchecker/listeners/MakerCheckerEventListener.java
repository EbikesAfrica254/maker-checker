package com.ebikes.makerchecker.listeners;

import org.springframework.stereotype.Component;

import com.ebikes.makerchecker.dtos.events.incoming.MakerCheckerRequest;
import com.ebikes.makerchecker.services.events.InboxService;
import com.ebikes.makerchecker.services.requests.RequestService;
import com.ebikes.makerchecker.support.context.EventContext;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class MakerCheckerEventListener implements IncomingEventHandler {

  private final InboxService inboxService;
  private final ObjectMapper objectMapper;
  private final RequestService requestService;

  @Override
  public void handle(byte[] payload) {
    MakerCheckerRequest event = deserialize(payload);

    log.debug(
        "Received maker-checker request: serviceReference={}, entityType={}, entityId={}",
        event.serviceReference(),
        event.entityType(),
        event.entityId());

    if (EventContext.absent()) {
      log.warn("No event context found, skipping event processing.");
      return;
    }

    if (!inboxService.receive(
        EventContext.getEventType(), event.serviceReference(), EventContext.getSourceService())) {
      return;
    }

    try {
      requestService.create(event);
      inboxService.markProcessed(event.serviceReference());
    } catch (Exception e) {
      log.error("Error processing maker-checker request: {}", e.getMessage());
    }
  }

  private MakerCheckerRequest deserialize(byte[] payload) {
    return objectMapper.readValue(payload, MakerCheckerRequest.class);
  }

  @Override
  public boolean matches(String routingKey) {
    return routingKey.endsWith(".maker-checker-request");
  }
}
