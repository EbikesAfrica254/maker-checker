package com.ebikes.makerchecker.database.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import com.ebikes.makerchecker.database.entities.bases.BaseEntity;
import com.ebikes.makerchecker.enums.CheckerOutcome;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SuperBuilder
@Table(name = "decisions", schema = "maker_checker")
public class Decision extends BaseEntity {

  @Column(name = "checker_id", nullable = false, length = 36)
  @NotNull private String checkerId;

  @Column(name = "decision", nullable = false, length = 50)
  @Enumerated(EnumType.STRING)
  @NotNull private CheckerOutcome outcome;

  @Column(name = "reason", columnDefinition = "TEXT")
  private String reason;

  @JoinColumn(name = "request_id", nullable = false, unique = true)
  @OneToOne(fetch = FetchType.LAZY)
  @NotNull private Request request;
}
