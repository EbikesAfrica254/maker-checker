package com.ebikes.makerchecker.database.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import com.ebikes.makerchecker.database.entities.bases.BaseEntity;
import com.ebikes.makerchecker.enums.FieldType;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SuperBuilder
@Table(name = "field_changes", schema = "maker_checker")
public class FieldChange extends BaseEntity {

  @Column(name = "field_name", nullable = false)
  @NotNull private String fieldName;

  @Column(name = "field_type", nullable = false, length = 50)
  @Enumerated(EnumType.STRING)
  @NotNull private FieldType fieldType;

  @Column(name = "new_value", columnDefinition = "TEXT")
  private String newValue;

  @Column(name = "old_value", columnDefinition = "TEXT")
  private String oldValue;

  @JoinColumn(name = "request_id", nullable = false)
  @ManyToOne(fetch = FetchType.LAZY)
  @NotNull private Request request;

  void setRequest(Request request) {
    this.request = request;
  }
}
