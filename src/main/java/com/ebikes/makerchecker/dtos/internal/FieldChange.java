package com.ebikes.makerchecker.dtos.internal;

import java.io.Serializable;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.ebikes.makerchecker.enums.FieldType;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record FieldChange(
    String fieldName, @NotNull FieldType fieldType, @NotBlank String newValue, String oldValue)
    implements Serializable {}
