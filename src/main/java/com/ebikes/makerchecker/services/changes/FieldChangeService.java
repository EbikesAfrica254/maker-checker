package com.ebikes.makerchecker.services.changes;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ebikes.makerchecker.database.entities.FieldChange;
import com.ebikes.makerchecker.dtos.responses.fieldchanges.FieldChangeResponse;
import com.ebikes.makerchecker.mappers.FieldChangeMapper;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class FieldChangeService {

  private final FieldChangeMapper fieldChangeMapper;

  public List<FieldChangeResponse> toResponses(List<FieldChange> changes) {
    return changes.stream().map(fieldChangeMapper::toFieldChangeResponse).toList();
  }
}
