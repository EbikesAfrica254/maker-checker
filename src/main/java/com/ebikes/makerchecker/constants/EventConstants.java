package com.ebikes.makerchecker.constants;

import com.ebikes.makerchecker.support.references.ReferenceGenerator;

import lombok.experimental.UtilityClass;

@UtilityClass
public class EventConstants {

  public static final class DomainEvents {

    private DomainEvents() {}

    public static final class Request {

      private Request() {}

      public static final String APPROVED = Source.HOST_SERVICE + ".request.approved";
      public static final String REJECTED = Source.HOST_SERVICE + ".request.rejected";
    }
  }

  public static final class Source {

    private Source() {
      // prevent instantiation
    }

    public static final String HOST_SERVICE = "maker-checker";

    public static String serviceReference() {
      return ReferenceGenerator.generateServiceReference(HOST_SERVICE);
    }
  }

  public static final class RoutingKeys {

    private RoutingKeys() {
      // prevent instantiation
    }

    public static final String NOTIFICATIONS_EMAIL = "notifications.email";
    public static final String NOTIFICATIONS_SMS = "notifications.sms";
    public static final String NOTIFICATIONS_SSE = "notifications.sse";
    public static final String NOTIFICATIONS_WHATSAPP = "notifications.whatsapp";

    public static String decision(String entityType, String outcome) {
      return Source.HOST_SERVICE + "." + entityType.toLowerCase().replace("_", "-") + "." + outcome;
    }
  }
}
