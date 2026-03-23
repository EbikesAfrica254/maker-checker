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
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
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

  @Builder
  public FieldChange(
      @NotNull String fieldName, @NotNull FieldType fieldType, String newValue, String oldValue) {

    this.fieldName = fieldName;
    this.fieldType = fieldType;
    this.newValue = newValue;
    this.oldValue = oldValue;
  }

  // package-private — only Request.addFieldChange and Request.removeFieldChange may call this
  void setRequest(Request request) {
    this.request = request;
  }
}
