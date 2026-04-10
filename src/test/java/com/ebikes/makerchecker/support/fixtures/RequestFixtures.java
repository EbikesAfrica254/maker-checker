package com.ebikes.makerchecker.support.fixtures;

import java.util.Map;
import java.util.UUID;

import com.ebikes.makerchecker.database.entities.Request;

public final class RequestFixtures {

  public static final String DEFAULT_MAKER_ID = "00000000-0000-0000-0000-000000000010";
  public static final String DEFAULT_ORGANIZATION_ID = "00000000-0000-0000-0000-000000000020";
  public static final String DEFAULT_ENTITY_TYPE = "ORGANIZATION";

  private RequestFixtures() {}

  public static Request pending() {
    return base().build();
  }

  public static Request pending(String makerId, String organizationId) {
    return base().makerId(makerId).organizationId(organizationId).build();
  }

  public static Request pending(String makerId) {
    return base().makerId(makerId).build();
  }

  public static Request approved() {
    Request request = base().build();
    request.approve();
    return request;
  }

  public static Request rejected() {
    Request request = base().build();
    request.reject();
    return request;
  }

  private static Request.RequestBuilder<?, ?> base() {
    return Request.builder()
        .entityId(UUID.randomUUID())
        .entityType(DEFAULT_ENTITY_TYPE)
        .makerId(DEFAULT_MAKER_ID)
        .organizationId(DEFAULT_ORGANIZATION_ID)
        .operationContext(Map.of("operation", "CREATE"))
        .serviceReference("maker-checker:" + UUID.randomUUID());
  }
}
