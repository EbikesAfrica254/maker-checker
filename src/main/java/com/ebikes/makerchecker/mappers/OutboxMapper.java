package com.ebikes.makerchecker.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.ebikes.makerchecker.database.entities.Outbox;
import com.ebikes.makerchecker.dtos.responses.outbox.OutboxResponse;

@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface OutboxMapper {

  OutboxResponse toResponse(Outbox outbox);
}
