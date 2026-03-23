package com.ebikes.makerchecker.database.specifications;

import java.util.List;
import java.util.Set;

import jakarta.persistence.criteria.Predicate;

import org.springframework.data.jpa.domain.Specification;

import com.ebikes.makerchecker.database.entities.Request;
import com.ebikes.makerchecker.dtos.requests.filters.RequestFilter;
import com.ebikes.makerchecker.enums.RequestStatus;
import com.ebikes.makerchecker.support.database.FilterUtilities;

public final class RequestSpecifications {

  public static final String FIELD_CREATED_AT = "createdAt";
  public static final String FIELD_ENTITY_ID = "entityId";
  public static final String FIELD_ENTITY_TYPE = "entityType";
  public static final String FIELD_MAKER_ID = "makerId";
  public static final String FIELD_ORGANIZATION_ID = "organizationId";
  public static final String FIELD_STATUS = "status";
  public static final String FIELD_UPDATED_AT = "updatedAt";

  public static final Set<String> ALLOWED_SORT_FIELDS =
      Set.of(FIELD_CREATED_AT, FIELD_STATUS, FIELD_UPDATED_AT);

  private RequestSpecifications() {
    // prevent instantiation
  }

  public static Specification<Request> buildSpecification(RequestFilter filter) {
    return (root, query, criteriaBuilder) -> {
      List<Predicate> predicates = new java.util.ArrayList<>();

      predicates.add(
          AuthorizationSpecifications.forRequests().toPredicate(root, query, criteriaBuilder));

      FilterUtilities.addIfPresent(
          predicates,
          root,
          query,
          criteriaBuilder,
          filter.getEntityType(),
          hasEntityType(filter.getEntityType()));

      FilterUtilities.addIfPresent(
          predicates,
          root,
          query,
          criteriaBuilder,
          filter.getMakerId(),
          hasMakerId(filter.getMakerId()));

      FilterUtilities.addIfPresent(
          predicates,
          root,
          query,
          criteriaBuilder,
          filter.getOrganizationId(),
          hasOrganizationId(filter.getOrganizationId()));

      if (filter.getStatus() != null) {
        predicates.add(hasStatus(filter.getStatus()).toPredicate(root, query, criteriaBuilder));
      }

      FilterUtilities.addDateRange(
          predicates,
          root,
          query,
          criteriaBuilder,
          FIELD_CREATED_AT,
          filter.getCreatedAtFrom(),
          filter.getCreatedAtTo());

      FilterUtilities.addDateRange(
          predicates,
          root,
          query,
          criteriaBuilder,
          FIELD_UPDATED_AT,
          filter.getUpdatedAtFrom(),
          filter.getUpdatedAtTo());

      return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
    };
  }

  private static Specification<Request> hasEntityType(String entityType) {
    return (root, query, criteriaBuilder) ->
        criteriaBuilder.equal(root.get(FIELD_ENTITY_TYPE), entityType);
  }

  private static Specification<Request> hasMakerId(String makerId) {
    return (root, query, criteriaBuilder) ->
        criteriaBuilder.equal(root.get(FIELD_MAKER_ID), makerId);
  }

  private static Specification<Request> hasOrganizationId(String organizationId) {
    return (root, query, criteriaBuilder) ->
        criteriaBuilder.equal(root.get(FIELD_ORGANIZATION_ID), organizationId);
  }

  private static Specification<Request> hasStatus(RequestStatus status) {
    return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get(FIELD_STATUS), status);
  }
}
