package com.ebikes.makerchecker.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.ebikes.makerchecker.database.entities.FieldChange;
import com.ebikes.makerchecker.dtos.responses.fieldchanges.FieldChangeResponse;

@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface FieldChangeMapper {

  FieldChangeResponse toFieldChangeResponse(FieldChange fieldChange);
}
