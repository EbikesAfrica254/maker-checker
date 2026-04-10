package com.ebikes.makerchecker.database.specifications;

import java.util.Set;

import org.springframework.data.jpa.domain.Specification;

import com.ebikes.makerchecker.database.entities.Request;
import com.ebikes.makerchecker.enums.RequestStatus;
import com.ebikes.makerchecker.enums.ResponseCode;
import com.ebikes.makerchecker.enums.UserRole;
import com.ebikes.makerchecker.exceptions.AuthorizationException;
import com.ebikes.makerchecker.support.context.ExecutionContext;
import com.ebikes.makerchecker.support.security.RBACUtilities;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public final class AuthorizationSpecifications {

  private AuthorizationSpecifications() {
    // prevent instantiation
  }

  public static Specification<Request> forRequests() {
    if (!(ExecutionContext.get() instanceof ExecutionContext.UserContext ctx)) {
      throw new AuthorizationException(
          ResponseCode.FORBIDDEN, "Requests are not accessible in system context");
    }

    Set<UserRole> roles = RBACUtilities.parseRoles(ctx.roles());

    if (RBACUtilities.hasSystemAdminRole(roles)) {
      log.debug("SYSTEM_ADMIN access: no filter applied for requests");
      return noFilter();
    }

    String organizationId = validateActiveOrganization(ctx);

    if (roles.contains(UserRole.ORGANIZATION_ADMIN)) {
      log.debug("ORGANIZATION_ADMIN access: filtering by organizationId={}", organizationId);
      return filterByOrganizationId(organizationId);
    }

    if (roles.contains(UserRole.BRANCH_ADMIN)) {
      String branchId = validateActiveBranch(ctx);
      log.debug(
          "BRANCH_ADMIN access: filtering by organizationId={}, branchId={}",
          organizationId,
          branchId);
      return filterByOrganizationId(organizationId).and(filterByBranchId(branchId));
    }

    log.debug(
        "MAKER/CHECKER access: filtering by organizationId={}, userId={}",
        organizationId,
        ctx.userId());

    return filterByOrganizationId(organizationId)
        .and(filterByMakerId(ctx.userId()).or(filterByPendingStatus()));
  }

  private static String validateActiveOrganization(ExecutionContext.UserContext ctx) {
    String activeOrganization = ctx.activeOrganization();
    if (activeOrganization == null || activeOrganization.isBlank()) {
      log.error("Missing active_organization claim for maker-checker request access");
      throw new AuthorizationException(
          ResponseCode.FORBIDDEN, "Organization context required for this operation");
    }
    return activeOrganization;
  }

  private static String validateActiveBranch(ExecutionContext.UserContext ctx) {
    String activeBranch = ctx.activeBranch();
    if (activeBranch == null || activeBranch.isBlank()) {
      log.error("Missing active_branch claim for BRANCH_ADMIN maker-checker request access");
      throw new AuthorizationException(
          ResponseCode.FORBIDDEN, "Branch context required for this operation");
    }
    return activeBranch;
  }

  private static Specification<Request> filterByBranchId(String branchId) {
    return (root, query, cb) -> cb.equal(root.get("branchId"), branchId);
  }

  private static Specification<Request> filterByMakerId(String userId) {
    return (root, query, cb) -> cb.equal(root.get("makerId"), userId);
  }

  private static Specification<Request> filterByOrganizationId(String organizationId) {
    return (root, query, cb) -> cb.equal(root.get("organizationId"), organizationId);
  }

  private static Specification<Request> filterByPendingStatus() {
    return (root, query, cb) -> cb.equal(root.get("status"), RequestStatus.PENDING);
  }

  private static <T> Specification<T> noFilter() {
    return (root, query, cb) -> cb.conjunction();
  }
}
