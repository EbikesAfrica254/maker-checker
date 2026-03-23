package com.ebikes.makerchecker.database.specifications;

import java.util.Set;

import org.springframework.data.jpa.domain.Specification;

import com.ebikes.makerchecker.database.entities.Request;
import com.ebikes.makerchecker.enums.RequestStatus;
import com.ebikes.makerchecker.enums.ResponseCode;
import com.ebikes.makerchecker.enums.UserRole;
import com.ebikes.makerchecker.exceptions.AuthorizationException;
import com.ebikes.makerchecker.support.context.ExecutionContext;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AuthorizationSpecifications {

  private AuthorizationSpecifications() {
    // prevent instantiation
  }

  public static Specification<Request> forRequests() {
    Set<String> roles = ExecutionContext.getRoles();

    if (hasRole(roles, UserRole.SYSTEM_ADMIN)) {
      log.debug("SYSTEM_ADMIN access: no filter applied for requests");
      return noFilter();
    }

    String organizationId = validateActiveOrganization();

    if (hasRole(roles, UserRole.ORGANIZATION_ADMIN)) {
      log.debug("ORGANIZATION_ADMIN access: filtering by organizationId={}", organizationId);
      return filterByOrganizationId(organizationId);
    }

    if (hasRole(roles, UserRole.BRANCH_ADMIN)) {
      String branchId = validateActiveBranch();
      log.debug(
          "BRANCH_ADMIN access: filtering by organizationId={}, branchId={}",
          organizationId,
          branchId);
      return filterByOrganizationId(organizationId).and(filterByBranchId(branchId));
    }

    String userId = validateUserId();
    log.debug(
        "MAKER/CHECKER access: filtering by organizationId={}, userId={}", organizationId, userId);

    return filterByOrganizationId(organizationId)
        .and(filterByMakerId(userId).or(filterByPendingStatus()));
  }

  private static Specification<Request> filterByBranchId(String branchId) {
    return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("branchId"), branchId);
  }

  private static Specification<Request> filterByMakerId(String userId) {
    return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("makerId"), userId);
  }

  private static Specification<Request> filterByOrganizationId(String organizationId) {
    return (root, query, criteriaBuilder) ->
        criteriaBuilder.equal(root.get("organizationId"), organizationId);
  }

  private static Specification<Request> filterByPendingStatus() {
    return (root, query, criteriaBuilder) ->
        criteriaBuilder.equal(root.get("status"), RequestStatus.PENDING);
  }

  private static <T> Specification<T> noFilter() {
    return (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();
  }

  private static boolean hasRole(Set<String> roles, UserRole role) {
    return roles.contains(role.name());
  }

  private static String validateActiveOrganization() {
    String activeOrganization = ExecutionContext.getActiveOrganization();
    if (activeOrganization == null || activeOrganization.isBlank()) {
      log.error("Missing active_organization claim for maker-checker request access");
      throw new AuthorizationException(
          ResponseCode.FORBIDDEN, "Organization context required for this operation");
    }
    return activeOrganization;
  }

  private static String validateActiveBranch() {
    String activeBranch = ExecutionContext.getActiveBranch();
    if (activeBranch == null || activeBranch.isBlank()) {
      log.error("Missing active_branch claim for BRANCH_ADMIN maker-checker request access");
      throw new AuthorizationException(
          ResponseCode.FORBIDDEN, "Branch context required for this operation");
    }
    return activeBranch;
  }

  private static String validateUserId() {
    String userId = ExecutionContext.getUserId();
    if (userId == null || userId.isBlank()) {
      log.error("Missing user_id claim for maker-checker request access");
      throw new AuthorizationException(
          ResponseCode.FORBIDDEN, "User identity required for this operation");
    }
    return userId;
  }
}
