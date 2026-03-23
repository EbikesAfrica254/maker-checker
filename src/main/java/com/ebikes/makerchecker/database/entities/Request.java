package com.ebikes.makerchecker.database.entities;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.ebikes.makerchecker.database.entities.bases.BaseEntity;
import com.ebikes.makerchecker.enums.RequestStatus;
import com.ebikes.makerchecker.enums.ResponseCode;
import com.ebikes.makerchecker.exceptions.ValidationException;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "requests", schema = "maker_checker")
public class Request extends BaseEntity {

  private static final Set<RequestStatus> TERMINAL_STATUSES =
      Set.of(RequestStatus.APPROVED, RequestStatus.CANCELLED, RequestStatus.REJECTED);

  @Column(name = "branch_id", length = 36)
  private String branchId;

  @OneToMany(mappedBy = "request", cascade = CascadeType.PERSIST, orphanRemoval = true)
  private final List<FieldChange> changes = new ArrayList<>();

  @Column(name = "decided_at", columnDefinition = "TIMESTAMPTZ")
  private OffsetDateTime decidedAt;

  @Column(name = "entity_id", nullable = false)
  @NotNull private UUID entityId;

  @Column(name = "entity_type", nullable = false, length = 100)
  @NotNull private String entityType;

  @Column(name = "maker_id", nullable = false, length = 36)
  @NotNull private String makerId;

  @Column(name = "operation_context", columnDefinition = "jsonb", nullable = false)
  @JdbcTypeCode(SqlTypes.JSON)
  @NotNull private Map<String, Serializable> operationContext;

  @Column(name = "organization_id", nullable = false, length = 36)
  @NotNull private String organizationId;

  @Column(name = "service_reference", length = 100, unique = true)
  private String serviceReference;

  @Column(name = "status", nullable = false, length = 50)
  @Enumerated(EnumType.STRING)
  @NotNull private RequestStatus status;

  @Column(name = "updated_at", columnDefinition = "TIMESTAMPTZ")
  private OffsetDateTime updatedAt;

  @Builder
  public Request(
      String branchId,
      @NotNull UUID entityId,
      @NotNull String entityType,
      @NotNull String makerId,
      @NotNull Map<String, Serializable> operationContext,
      @NotNull String organizationId,
      String serviceReference) {

    this.branchId = branchId;
    this.entityId = entityId;
    this.entityType = entityType;
    this.makerId = makerId;
    this.operationContext = Collections.unmodifiableMap(operationContext);
    this.organizationId = organizationId;
    this.serviceReference = serviceReference;
    this.status = RequestStatus.PENDING;
  }

  public void approve() {
    requireNonTerminal();
    this.status = RequestStatus.APPROVED;
    this.decidedAt = OffsetDateTime.now(ZoneOffset.UTC);
  }

  public void cancel() {
    requireNonTerminal();
    this.status = RequestStatus.CANCELLED;
    this.decidedAt = OffsetDateTime.now(ZoneOffset.UTC);
  }

  public void reject() {
    requireNonTerminal();
    this.status = RequestStatus.REJECTED;
    this.decidedAt = OffsetDateTime.now(ZoneOffset.UTC);
  }

  public void addFieldChange(FieldChange fieldChange) {
    requireNonTerminal();
    changes.add(fieldChange);
    fieldChange.setRequest(this);
  }

  public List<FieldChange> getChanges() {
    return Collections.unmodifiableList(changes);
  }

  @PreUpdate
  protected void onUpdate() {
    this.updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
  }

  private void requireNonTerminal() {
    if (TERMINAL_STATUSES.contains(this.status)) {
      throw new ValidationException(
          ResponseCode.INVALID_STATE,
          "Request is already in a terminal state and cannot be modified. Current status: "
              + this.status,
          "status",
          this.status);
    }
  }
}
