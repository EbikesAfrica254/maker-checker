package com.ebikes.makerchecker.dtos.events.internal;

import java.io.Serializable;
import java.util.UUID;

import com.ebikes.makerchecker.dtos.events.outgoing.MakerCheckerDecision;

public record ApprovalEvent(
    String branchId,
    UUID entityId,
    String entityType,
    String makerId,
    String checkerId,
    String organizationId,
    String serviceReference,
    MakerCheckerDecision decisionEvent)
    implements Serializable {}
