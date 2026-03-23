package com.ebikes.makerchecker.dtos.responses.fieldchanges;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.UUID;

import com.ebikes.makerchecker.enums.FieldType;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record FieldChangeResponse(
    OffsetDateTime createdAt,
    String fieldName,
    FieldType fieldType,
    UUID id,
    String newValue,
    String oldValue)
    implements Serializable {}
