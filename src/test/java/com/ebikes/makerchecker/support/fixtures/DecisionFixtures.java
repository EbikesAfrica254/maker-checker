package com.ebikes.makerchecker.support.fixtures;

import com.ebikes.makerchecker.database.entities.Decision;
import com.ebikes.makerchecker.database.entities.Request;
import com.ebikes.makerchecker.enums.CheckerOutcome;

public final class DecisionFixtures {

  public static final String DEFAULT_CHECKER_ID = "00000000-0000-0000-0000-000000000030";

  private DecisionFixtures() {}

  public static Decision approved(Request request) {
    return base(request, CheckerOutcome.APPROVED).reason("Looks good").build();
  }

  private static Decision.DecisionBuilder<?, ?> base(Request request, CheckerOutcome outcome) {
    return Decision.builder().checkerId(DEFAULT_CHECKER_ID).outcome(outcome).request(request);
  }
}
