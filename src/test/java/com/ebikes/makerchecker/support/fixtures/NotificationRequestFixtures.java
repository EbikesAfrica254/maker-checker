package com.ebikes.makerchecker.support.fixtures;

import java.util.UUID;

import com.ebikes.makerchecker.dtos.events.outgoing.NotificationRequest;
import com.ebikes.makerchecker.enums.ChannelType;
import com.ebikes.makerchecker.enums.NotificationCategory;

public final class NotificationRequestFixtures {

  private NotificationRequestFixtures() {}

  public static NotificationRequest sse() {
    return base(ChannelType.SSE);
  }

  public static NotificationRequest email() {
    return base(ChannelType.EMAIL);
  }

  public static NotificationRequest sms() {
    return base(ChannelType.SMS);
  }

  private static NotificationRequest base(ChannelType channel) {
    return new NotificationRequest(
        null,
        NotificationCategory.OPERATIONAL,
        channel,
        "maker-checker.request",
        RequestFixtures.DEFAULT_ORGANIZATION_ID,
        RequestFixtures.DEFAULT_MAKER_ID,
        "maker-checker:" + UUID.randomUUID(),
        null,
        null,
        null,
        null);
  }
}
