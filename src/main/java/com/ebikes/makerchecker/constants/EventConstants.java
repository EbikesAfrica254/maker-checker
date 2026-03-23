package com.ebikes.makerchecker.constants;

import com.ebikes.makerchecker.support.references.ReferenceGenerator;

import lombok.experimental.UtilityClass;

@UtilityClass
public class EventConstants {

  public static final class EventSource {

    private EventSource() {
      // prevent instantiation
    }

    public static final String HOST_SERVICE = "maker-checker";

    public static String serviceReference() {
      return ReferenceGenerator.generateServiceReference(HOST_SERVICE);
    }
  }

  public static final class MessageHeaders {

    private MessageHeaders() {
      // prevent instantiation
    }

    public static final String EVENT_TYPE = "entityType";
    public static final String OUTBOX_ID = "outboxId";
    public static final String ROUTING_KEY = "routingKey";
  }

  public static final class RoutingKeys {

    private RoutingKeys() {
      // prevent instantiation
    }

    // outbound audit routing keys — pattern: <service>.<domain>.audit → matches *.*.audit
    public static String audit(String domain) {
      return domain + ".audit";
    }

    // inbound routing keys

    // decision routing keys — pattern: maker-checker.<entity-type>.<outcome>
    // matched by consuming services e.g. organizations binds on maker-checker.organization.#
    public static String decision(String entityType, String outcome) {
      return EventSource.HOST_SERVICE
          + "."
          + entityType.toLowerCase().replace("_", "-")
          + "."
          + outcome;
    }
  }
}
