package com.ebikes.makerchecker.database.specifications;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.ebikes.makerchecker.database.entities.Request;
import com.ebikes.makerchecker.database.repositories.RequestRepository;
import com.ebikes.makerchecker.dtos.requests.filters.RequestFilter;
import com.ebikes.makerchecker.enums.RequestStatus;
import com.ebikes.makerchecker.enums.UserRole;
import com.ebikes.makerchecker.support.context.ExecutionContext;
import com.ebikes.makerchecker.support.fixtures.RequestFixtures;
import com.ebikes.makerchecker.support.fixtures.SecurityFixtures;
import com.ebikes.makerchecker.support.infrastructure.AbstractRepositoryTest;

@DisplayName("RequestSpecifications")
class RequestSpecificationsTest extends AbstractRepositoryTest {

  @Autowired private RequestRepository repository;

  private static final String OTHER_MAKER_ID = "00000000-0000-0000-0000-000000000099";

  @BeforeEach
  void setUp() {
    ExecutionContext.set(
        SecurityFixtures.TEST_USER_ID,
        RequestFixtures.DEFAULT_ORGANIZATION_ID,
        null,
        SecurityFixtures.TEST_EMAIL,
        Set.of(),
        SecurityFixtures.TEST_PHONE_NUMBER,
        Set.of(UserRole.ORGANIZATION_ADMIN.name()));
  }

  @AfterEach
  void tearDown() {
    repository.deleteAll();
    ExecutionContext.clear();
  }

  @Nested
  @DisplayName("No filter")
  class NoFilter {

    @Test
    @DisplayName("should return all records when no filter is applied")
    void shouldReturnAllRecords() {
      repository.saveAll(
          List.of(
              RequestFixtures.pending(), RequestFixtures.approved(), RequestFixtures.rejected()));

      List<Request> results =
          repository.findAll(RequestSpecifications.buildSpecification(new RequestFilter()));

      assertThat(results).hasSize(3);
    }
  }

  @Nested
  @DisplayName("Filter by entity type")
  class FilterByEntityType {

    @Test
    @DisplayName("should return records matching entity type")
    void shouldReturnMatchingEntityType() {
      repository.saveAll(List.of(RequestFixtures.pending(), RequestFixtures.pending()));

      RequestFilter filter = new RequestFilter();
      filter.setEntityType(RequestFixtures.DEFAULT_ENTITY_TYPE);

      List<Request> results = repository.findAll(RequestSpecifications.buildSpecification(filter));

      assertThat(results)
          .hasSize(2)
          .allMatch(r -> r.getEntityType().equalsIgnoreCase(RequestFixtures.DEFAULT_ENTITY_TYPE));
    }

    @Test
    @DisplayName("should match entity type case-insensitively")
    void shouldMatchEntityTypeCaseInsensitively() {
      repository.saveAll(List.of(RequestFixtures.pending(), RequestFixtures.pending()));

      RequestFilter filter = new RequestFilter();
      filter.setEntityType(RequestFixtures.DEFAULT_ENTITY_TYPE.toLowerCase());

      List<Request> results = repository.findAll(RequestSpecifications.buildSpecification(filter));

      assertThat(results).hasSize(2);
    }

    @Test
    @DisplayName("should return nothing for unknown entity type")
    void shouldReturnNothingForUnknownEntityType() {
      repository.save(RequestFixtures.pending());

      RequestFilter filter = new RequestFilter();
      filter.setEntityType("UNKNOWN_ENTITY");

      List<Request> results = repository.findAll(RequestSpecifications.buildSpecification(filter));

      assertThat(results).isEmpty();
    }
  }

  @Nested
  @DisplayName("Filter by maker ID")
  class FilterByMakerId {

    @Test
    @DisplayName("should return only requests from the specified maker")
    void shouldReturnOnlyRequestsFromSpecifiedMaker() {
      repository.saveAll(
          List.of(RequestFixtures.pending(), RequestFixtures.pending(OTHER_MAKER_ID)));

      RequestFilter filter = new RequestFilter();
      filter.setMakerId(RequestFixtures.DEFAULT_MAKER_ID);

      List<Request> results = repository.findAll(RequestSpecifications.buildSpecification(filter));

      assertThat(results)
          .hasSize(1)
          .allMatch(r -> r.getMakerId().equals(RequestFixtures.DEFAULT_MAKER_ID));
    }

    @Test
    @DisplayName("should return nothing for unknown maker ID")
    void shouldReturnNothingForUnknownMakerId() {
      repository.save(RequestFixtures.pending());

      RequestFilter filter = new RequestFilter();
      filter.setMakerId("00000000-0000-0000-0000-000000000000");

      List<Request> results = repository.findAll(RequestSpecifications.buildSpecification(filter));

      assertThat(results).isEmpty();
    }
  }

  @Nested
  @DisplayName("Filter by status")
  class FilterByStatus {

    @Test
    @DisplayName("should return only PENDING requests")
    void shouldReturnOnlyPendingRequests() {
      repository.saveAll(
          List.of(
              RequestFixtures.pending(), RequestFixtures.approved(), RequestFixtures.rejected()));

      RequestFilter filter = new RequestFilter();
      filter.setStatus(RequestStatus.PENDING);

      List<Request> results = repository.findAll(RequestSpecifications.buildSpecification(filter));

      assertThat(results).hasSize(1).allMatch(r -> r.getStatus() == RequestStatus.PENDING);
    }

    @Test
    @DisplayName("should return only APPROVED requests")
    void shouldReturnOnlyApprovedRequests() {
      repository.saveAll(
          List.of(
              RequestFixtures.pending(), RequestFixtures.approved(), RequestFixtures.rejected()));

      RequestFilter filter = new RequestFilter();
      filter.setStatus(RequestStatus.APPROVED);

      List<Request> results = repository.findAll(RequestSpecifications.buildSpecification(filter));

      assertThat(results).hasSize(1).allMatch(r -> r.getStatus() == RequestStatus.APPROVED);
    }

    @Test
    @DisplayName("should return only REJECTED requests")
    void shouldReturnOnlyRejectedRequests() {
      repository.saveAll(
          List.of(
              RequestFixtures.pending(), RequestFixtures.approved(), RequestFixtures.rejected()));

      RequestFilter filter = new RequestFilter();
      filter.setStatus(RequestStatus.REJECTED);

      List<Request> results = repository.findAll(RequestSpecifications.buildSpecification(filter));

      assertThat(results).hasSize(1).allMatch(r -> r.getStatus() == RequestStatus.REJECTED);
    }
  }

  @Nested
  @DisplayName("Filter by createdAt date range")
  class FilterByCreatedAtDateRange {

    @Test
    @DisplayName("createdAtFrom in the future returns nothing")
    void createdAtFromInFutureReturnsNothing() {
      repository.save(RequestFixtures.pending());

      RequestFilter filter = new RequestFilter();
      filter.setCreatedAtFrom(OffsetDateTime.now(ZoneOffset.UTC).plusMinutes(1));

      List<Request> results = repository.findAll(RequestSpecifications.buildSpecification(filter));

      assertThat(results).isEmpty();
    }

    @Test
    @DisplayName("createdAtTo in the past returns nothing")
    void createdAtToInPastReturnsNothing() {
      repository.save(RequestFixtures.pending());

      RequestFilter filter = new RequestFilter();
      filter.setCreatedAtTo(OffsetDateTime.now(ZoneOffset.UTC).minusMinutes(1));

      List<Request> results = repository.findAll(RequestSpecifications.buildSpecification(filter));

      assertThat(results).isEmpty();
    }

    @Test
    @DisplayName("createdAtFrom and createdAtTo spanning now returns all records")
    void createdAtRangeSpanningNowReturnsAll() {
      repository.saveAll(List.of(RequestFixtures.pending(), RequestFixtures.pending()));

      RequestFilter filter = new RequestFilter();
      filter.setCreatedAtFrom(OffsetDateTime.now(ZoneOffset.UTC).minusMinutes(1));
      filter.setCreatedAtTo(OffsetDateTime.now(ZoneOffset.UTC).plusMinutes(1));

      List<Request> results = repository.findAll(RequestSpecifications.buildSpecification(filter));

      assertThat(results).hasSize(2);
    }
  }

  @Nested
  @DisplayName("Filter by updatedAt date range")
  class FilterByUpdatedAtDateRange {

    @Test
    @DisplayName("updatedAtFrom in the future returns nothing")
    void updatedAtFromInFutureReturnsNothing() {
      repository.save(RequestFixtures.pending());

      RequestFilter filter = new RequestFilter();
      filter.setUpdatedAtFrom(OffsetDateTime.now(ZoneOffset.UTC).plusMinutes(1));

      List<Request> results = repository.findAll(RequestSpecifications.buildSpecification(filter));

      assertThat(results).isEmpty();
    }

    @Test
    @DisplayName("updatedAtTo in the past returns nothing")
    void updatedAtToInPastReturnsNothing() {
      repository.save(RequestFixtures.pending());

      RequestFilter filter = new RequestFilter();
      filter.setUpdatedAtTo(OffsetDateTime.now(ZoneOffset.UTC).minusMinutes(1));

      List<Request> results = repository.findAll(RequestSpecifications.buildSpecification(filter));

      assertThat(results).isEmpty();
    }
  }

  @Nested
  @DisplayName("Combined filters")
  class CombinedFilters {

    @Test
    @DisplayName("status and makerId combined returns correct subset")
    void statusAndMakerIdCombinedReturnsCorrectSubset() {
      repository.saveAll(
          List.of(
              RequestFixtures.pending(),
              RequestFixtures.approved(),
              RequestFixtures.pending(OTHER_MAKER_ID)));

      RequestFilter filter = new RequestFilter();
      filter.setStatus(RequestStatus.PENDING);
      filter.setMakerId(RequestFixtures.DEFAULT_MAKER_ID);

      List<Request> results = repository.findAll(RequestSpecifications.buildSpecification(filter));

      assertThat(results)
          .hasSize(1)
          .first()
          .satisfies(
              r -> {
                assertThat(r.getStatus()).isEqualTo(RequestStatus.PENDING);
                assertThat(r.getMakerId()).isEqualTo(RequestFixtures.DEFAULT_MAKER_ID);
              });
    }
  }
}
