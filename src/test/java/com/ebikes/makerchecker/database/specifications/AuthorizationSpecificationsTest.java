package com.ebikes.makerchecker.database.specifications;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.ebikes.makerchecker.database.entities.Request;
import com.ebikes.makerchecker.database.repositories.RequestRepository;
import com.ebikes.makerchecker.enums.UserRole;
import com.ebikes.makerchecker.exceptions.AuthorizationException;
import com.ebikes.makerchecker.support.context.ExecutionContext;
import com.ebikes.makerchecker.support.fixtures.RequestFixtures;
import com.ebikes.makerchecker.support.fixtures.SecurityFixtures;
import com.ebikes.makerchecker.support.infrastructure.AbstractRepositoryTest;

@DisplayName("AuthorizationSpecifications")
class AuthorizationSpecificationsTest extends AbstractRepositoryTest {

  @Autowired private RequestRepository repository;

  private static final String OTHER_ORG_ID = "00000000-0000-0000-0000-000000000099";
  private static final String OTHER_MAKER_ID = "00000000-0000-0000-0000-000000000098";
  private static final String BRANCH_ID = "00000000-0000-0000-0000-000000000097";
  private static final String OTHER_BRANCH_ID = "00000000-0000-0000-0000-000000000096";

  // Inline helper — branchId support not in RequestFixtures
  private Request pendingInBranch(String organizationId, String branchId) {
    return Request.builder()
        .entityId(UUID.randomUUID())
        .entityType(RequestFixtures.DEFAULT_ENTITY_TYPE)
        .makerId(RequestFixtures.DEFAULT_MAKER_ID)
        .organizationId(organizationId)
        .branchId(branchId)
        .operationContext(java.util.Map.of("operation", "CREATE"))
        .serviceReference("maker-checker:" + UUID.randomUUID())
        .build();
  }

  @AfterEach
  void tearDown() {
    repository.deleteAll();
    ExecutionContext.clear();
  }

  @Nested
  @DisplayName("SYSTEM_ADMIN access")
  class SystemAdminAccess {

    @BeforeEach
    void setUp() {
      ExecutionContext.set(
          SecurityFixtures.TEST_USER_ID,
          null,
          null,
          SecurityFixtures.TEST_EMAIL,
          Set.of(),
          SecurityFixtures.TEST_PHONE_NUMBER,
          Set.of(UserRole.SYSTEM_ADMIN.name()));
    }

    @Test
    @DisplayName("should return all requests regardless of organization")
    void shouldReturnAllRequests() {
      repository.saveAll(
          List.of(RequestFixtures.pending(), pendingInBranch(OTHER_ORG_ID, BRANCH_ID)));

      List<Request> results = repository.findAll(AuthorizationSpecifications.forRequests());

      assertThat(results).hasSize(2);
    }

    @Test
    @DisplayName("should return requests in any status")
    void shouldReturnRequestsInAnyStatus() {
      repository.saveAll(
          List.of(
              RequestFixtures.pending(), RequestFixtures.approved(), RequestFixtures.rejected()));

      List<Request> results = repository.findAll(AuthorizationSpecifications.forRequests());

      assertThat(results).hasSize(3);
    }
  }

  @Nested
  @DisplayName("ORGANIZATION_ADMIN access")
  class OrganizationAdminAccess {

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

    @Test
    @DisplayName("should return all requests within the active organization")
    void shouldReturnRequestsInActiveOrganization() {
      repository.saveAll(
          List.of(
              RequestFixtures.pending(), RequestFixtures.approved(), RequestFixtures.rejected()));

      List<Request> results = repository.findAll(AuthorizationSpecifications.forRequests());

      assertThat(results)
          .hasSize(3)
          .allMatch(r -> r.getOrganizationId().equals(RequestFixtures.DEFAULT_ORGANIZATION_ID));
    }

    @Test
    @DisplayName("should not return requests from a different organization")
    void shouldExcludeRequestsFromOtherOrganization() {
      repository.saveAll(List.of(RequestFixtures.pending(), pendingInBranch(OTHER_ORG_ID, null)));

      List<Request> results = repository.findAll(AuthorizationSpecifications.forRequests());

      assertThat(results)
          .hasSize(1)
          .allMatch(r -> r.getOrganizationId().equals(RequestFixtures.DEFAULT_ORGANIZATION_ID));
    }
  }

  @Nested
  @DisplayName("BRANCH_ADMIN access")
  class BranchAdminAccess {

    @BeforeEach
    void setUp() {
      ExecutionContext.set(
          SecurityFixtures.TEST_USER_ID,
          RequestFixtures.DEFAULT_ORGANIZATION_ID,
          BRANCH_ID,
          SecurityFixtures.TEST_EMAIL,
          Set.of(),
          SecurityFixtures.TEST_PHONE_NUMBER,
          Set.of(UserRole.BRANCH_ADMIN.name()));
    }

    @Test
    @DisplayName("should return only requests matching organization and branch")
    void shouldReturnRequestsMatchingOrganizationAndBranch() {
      repository.saveAll(
          List.of(
              pendingInBranch(RequestFixtures.DEFAULT_ORGANIZATION_ID, BRANCH_ID),
              pendingInBranch(RequestFixtures.DEFAULT_ORGANIZATION_ID, OTHER_BRANCH_ID),
              pendingInBranch(OTHER_ORG_ID, BRANCH_ID)));

      List<Request> results = repository.findAll(AuthorizationSpecifications.forRequests());

      assertThat(results)
          .hasSize(1)
          .allMatch(
              r ->
                  r.getOrganizationId().equals(RequestFixtures.DEFAULT_ORGANIZATION_ID)
                      && BRANCH_ID.equals(r.getBranchId()));
    }

    @Test
    @DisplayName("should not return requests from a different branch in the same organization")
    void shouldExcludeRequestsFromOtherBranch() {
      repository.saveAll(
          List.of(
              pendingInBranch(RequestFixtures.DEFAULT_ORGANIZATION_ID, BRANCH_ID),
              pendingInBranch(RequestFixtures.DEFAULT_ORGANIZATION_ID, OTHER_BRANCH_ID)));

      List<Request> results = repository.findAll(AuthorizationSpecifications.forRequests());

      assertThat(results).hasSize(1).allMatch(r -> BRANCH_ID.equals(r.getBranchId()));
    }
  }

  @Nested
  @DisplayName("MAKER / CHECKER access")
  class MakerCheckerAccess {

    @BeforeEach
    void setUp() {
      ExecutionContext.set(
          RequestFixtures.DEFAULT_MAKER_ID,
          RequestFixtures.DEFAULT_ORGANIZATION_ID,
          null,
          SecurityFixtures.TEST_EMAIL,
          Set.of(),
          SecurityFixtures.TEST_PHONE_NUMBER,
          Set.of(UserRole.ORGANIZATION_MAKER.name()));
    }

    @Test
    @DisplayName("should return own requests in any status")
    void shouldReturnOwnRequestsInAnyStatus() {
      repository.saveAll(
          List.of(
              RequestFixtures.pending(), RequestFixtures.approved(), RequestFixtures.rejected()));

      List<Request> results = repository.findAll(AuthorizationSpecifications.forRequests());

      assertThat(results)
          .hasSize(3)
          .allMatch(r -> r.getMakerId().equals(RequestFixtures.DEFAULT_MAKER_ID));
    }

    @Test
    @DisplayName("should return PENDING requests from other makers in the same organization")
    void shouldReturnPendingRequestsFromOtherMakers() {
      repository.saveAll(List.of(RequestFixtures.pending(OTHER_MAKER_ID)));

      List<Request> results = repository.findAll(AuthorizationSpecifications.forRequests());

      assertThat(results).hasSize(1).allMatch(r -> r.getMakerId().equals(OTHER_MAKER_ID));
    }

    @Test
    @DisplayName("should not return non-PENDING requests from other makers")
    void shouldExcludeNonPendingRequestsFromOtherMakers() {
      Request approved = RequestFixtures.pending(OTHER_MAKER_ID);
      approved.approve(); // transition to APPROVED before save
      repository.save(approved);

      List<Request> results = repository.findAll(AuthorizationSpecifications.forRequests());

      assertThat(results).isEmpty();
    }

    @Test
    @DisplayName("should not return requests from a different organization")
    void shouldExcludeRequestsFromOtherOrganization() {
      repository.save(pendingInBranch(OTHER_ORG_ID, null));

      List<Request> results = repository.findAll(AuthorizationSpecifications.forRequests());

      assertThat(results).isEmpty();
    }
  }

  @Nested
  @DisplayName("Authorization guards — missing context")
  class AuthorizationGuards {

    @Test
    @DisplayName(
        "should throw AuthorizationException when activeOrganization is missing for"
            + " ORGANIZATION_ADMIN")
    void shouldThrowWhenOrganizationMissing() {
      ExecutionContext.set(
          SecurityFixtures.TEST_USER_ID,
          null,
          null,
          SecurityFixtures.TEST_EMAIL,
          Set.of(),
          SecurityFixtures.TEST_PHONE_NUMBER,
          Set.of(UserRole.ORGANIZATION_ADMIN.name()));

      assertThatThrownBy(() -> repository.findAll(AuthorizationSpecifications.forRequests()))
          .isInstanceOf(AuthorizationException.class);
    }

    @Test
    @DisplayName(
        "should throw AuthorizationException when activeBranch is missing for BRANCH_ADMIN")
    void shouldThrowWhenBranchMissing() {
      ExecutionContext.set(
          SecurityFixtures.TEST_USER_ID,
          RequestFixtures.DEFAULT_ORGANIZATION_ID,
          null, // no branch
          SecurityFixtures.TEST_EMAIL,
          Set.of(),
          SecurityFixtures.TEST_PHONE_NUMBER,
          Set.of(UserRole.BRANCH_ADMIN.name()));

      assertThatThrownBy(() -> repository.findAll(AuthorizationSpecifications.forRequests()))
          .isInstanceOf(AuthorizationException.class);
    }
  }
}
