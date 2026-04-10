package com.ebikes.makerchecker.integration.services.events;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.ebikes.makerchecker.database.entities.Inbox;
import com.ebikes.makerchecker.database.repositories.InboxRepository;
import com.ebikes.makerchecker.services.events.InboxService;
import com.ebikes.makerchecker.support.infrastructure.AbstractIntegrationTest;
import com.ebikes.makerchecker.support.references.ReferenceGenerator;

class InboxServiceIT extends AbstractIntegrationTest {

  @Autowired private InboxService inboxService;
  @Autowired private InboxRepository inboxRepository;

  private static final String SOURCE_CONTEXT = "organizations";
  private static final String MAKER_CHECKER_REQUEST = "organizations.organization.maker-checker";
  private static final String SERVICE_REFERENCE =
      ReferenceGenerator.generateServiceReference(SOURCE_CONTEXT);

  @BeforeEach
  void setUp() {
    inboxRepository.deleteAll();
  }

  @Nested
  class Receive {

    @Test
    @DisplayName("returns true and persists record for new event")
    void returnsTrueAndPersistsRecordForNewEvent() {
      boolean result =
          inboxService.receive(MAKER_CHECKER_REQUEST, SERVICE_REFERENCE, SOURCE_CONTEXT);

      assertThat(result).isTrue();
      assertThat(inboxRepository.findAll())
          .hasSize(1)
          .first()
          .satisfies(
              inbox -> {
                assertThat(inbox.getEntityType()).isEqualTo(MAKER_CHECKER_REQUEST);
                assertThat(inbox.getSourceContext()).isEqualTo(SOURCE_CONTEXT);
                assertThat(inbox.getReceivedAt()).isNotNull();
                assertThat(inbox.getProcessedAt()).isNull();
              });
    }

    @Test
    @DisplayName("returns false for duplicate service reference")
    void returnsFalseForDuplicateServiceReference() {
      inboxService.receive(MAKER_CHECKER_REQUEST, SERVICE_REFERENCE, SOURCE_CONTEXT);

      boolean result =
          inboxService.receive(MAKER_CHECKER_REQUEST, SERVICE_REFERENCE, SOURCE_CONTEXT);

      assertThat(result).isFalse();
      assertThat(inboxRepository.findAll()).hasSize(1);
    }
  }

  @Nested
  class MarkProcessed {

    @Test
    @DisplayName("sets processedAt")
    void setsProcessedAt() {
      inboxRepository.save(new Inbox(MAKER_CHECKER_REQUEST, SERVICE_REFERENCE, SOURCE_CONTEXT));

      inboxService.markProcessed(SERVICE_REFERENCE);

      assertThat(inboxRepository.findById(SERVICE_REFERENCE))
          .isPresent()
          .get()
          .satisfies(inbox -> assertThat(inbox.getProcessedAt()).isNotNull());
    }

    @Test
    @DisplayName("throws when already processed")
    void throwsWhenAlreadyProcessed() {
      Inbox inbox = new Inbox(MAKER_CHECKER_REQUEST, SERVICE_REFERENCE, SOURCE_CONTEXT);
      inbox.markProcessed();
      inboxRepository.save(inbox);

      assertThatThrownBy(() -> inboxService.markProcessed(SERVICE_REFERENCE))
          .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("throws when service reference not found")
    void throwsWhenServiceReferenceNotFound() {
      assertThatThrownBy(() -> inboxService.markProcessed("non-existent"))
          .isInstanceOf(IllegalStateException.class);
    }
  }
}
