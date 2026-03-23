package com.ebikes.makerchecker.mappers;

import org.mapstruct.Mapper;

import com.ebikes.makerchecker.database.entities.Outbox;
import com.ebikes.makerchecker.dtos.responses.outbox.OutboxResponse;

@Mapper(componentModel = "spring")
public interface OutboxMapper {

  OutboxResponse toResponse(Outbox outbox);
}
