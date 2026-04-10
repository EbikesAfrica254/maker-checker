package com.ebikes.makerchecker.listeners;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ebikes.makerchecker.dtos.events.incoming.MakerCheckerRequest;
import com.ebikes.makerchecker.services.events.InboxService;
import com.ebikes.makerchecker.services.requests.RequestService;
import com.ebikes.makerchecker.support.context.EventContext;
import com.ebikes.makerchecker.support.fixtures.MakerCheckerFixtures;

import tools.jackson.databind.ObjectMapper;

@DisplayName("MakerCheckerEventListener")
@ExtendWith(MockitoExtension.class)
class MakerCheckerEventListenerTest {

  private static final byte[] PAYLOAD = "{}".getBytes();
  private static final String EVENT_TYPE = "LOAN";
  private static final String SOURCE_SERVICE = "maker-checker";
  private static final String ROUTING_KEY = "loans.maker-checker-request";

  @Mock private InboxService inboxService;
  @Mock private ObjectMapper objectMapper;
  @Mock private RequestService requestService;

  private MakerCheckerEventListener listener;

  @BeforeEach
  void setUp() {
    listener = new MakerCheckerEventListener(inboxService, objectMapper, requestService);
  }

  @AfterEach
  void tearDown() {
    EventContext.clear();
  }

  @Nested
  @DisplayName("handle")
  class Handle {

    @Test
    @DisplayName("should skip when event context is absent")
    void shouldSkipWhenEventContextAbsent() {
      MakerCheckerRequest event = MakerCheckerFixtures.request();
      when(objectMapper.convertValue(PAYLOAD, MakerCheckerRequest.class)).thenReturn(event);

      listener.handle(PAYLOAD);

      verifyNoInteractions(inboxService, requestService);
    }

    @Test
    @DisplayName("should skip when inbox detects duplicate")
    void shouldSkipWhenDuplicate() {
      MakerCheckerRequest event = MakerCheckerFixtures.request();
      when(objectMapper.convertValue(PAYLOAD, MakerCheckerRequest.class)).thenReturn(event);
      setEventContext();

      when(inboxService.receive(EVENT_TYPE, event.serviceReference(), SOURCE_SERVICE))
          .thenReturn(false);

      listener.handle(PAYLOAD);

      verifyNoInteractions(requestService);
      verify(inboxService, never()).markProcessed(any());
    }

    @Test
    @DisplayName("should create request and mark processed on happy path")
    void shouldCreateRequestAndMarkProcessed() {
      MakerCheckerRequest event = MakerCheckerFixtures.request();
      when(objectMapper.convertValue(PAYLOAD, MakerCheckerRequest.class)).thenReturn(event);
      setEventContext();

      when(inboxService.receive(EVENT_TYPE, event.serviceReference(), SOURCE_SERVICE))
          .thenReturn(true);

      listener.handle(PAYLOAD);

      verify(requestService).create(event);
      verify(inboxService).markProcessed(event.serviceReference());
    }

    @Test
    @DisplayName("should swallow exception and not mark processed when create fails")
    void shouldSwallowExceptionWhenCreateFails() {
      MakerCheckerRequest event = MakerCheckerFixtures.request();
      when(objectMapper.convertValue(PAYLOAD, MakerCheckerRequest.class)).thenReturn(event);
      setEventContext();

      when(inboxService.receive(EVENT_TYPE, event.serviceReference(), SOURCE_SERVICE))
          .thenReturn(true);
      org.mockito.Mockito.doThrow(new RuntimeException("db error"))
          .when(requestService)
          .create(event);

      listener.handle(PAYLOAD);

      verify(inboxService, never()).markProcessed(any());
    }
  }

  @Nested
  @DisplayName("matches")
  class Matches {

    @Test
    @DisplayName("should return true when routing key ends with .maker-checker-request")
    void shouldReturnTrueForMatchingKey() {
      assertThat(listener.matches(ROUTING_KEY)).isTrue();
    }

    @Test
    @DisplayName("should return false when routing key does not match")
    void shouldReturnFalseForNonMatchingKey() {
      assertThat(listener.matches("loans.some-other-event")).isFalse();
    }
  }

  private static void setEventContext() {
    EventContext.set("outbox-123", EVENT_TYPE, ROUTING_KEY, SOURCE_SERVICE);
  }
}
