package com.ebikes.makerchecker.services.changes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ebikes.makerchecker.database.entities.FieldChange;
import com.ebikes.makerchecker.dtos.responses.fieldchanges.FieldChangeResponse;
import com.ebikes.makerchecker.enums.FieldType;
import com.ebikes.makerchecker.mappers.FieldChangeMapper;

@DisplayName("FieldChangeService")
@ExtendWith(MockitoExtension.class)
class FieldChangeServiceTest {

  @Mock private FieldChangeMapper fieldChangeMapper;

  private FieldChangeService service;

  @BeforeEach
  void setUp() {
    service = new FieldChangeService(fieldChangeMapper);
  }

  @Test
  @DisplayName("should return empty list when no changes provided")
  void shouldReturnEmptyListWhenNoChanges() {
    List<FieldChangeResponse> result = service.toResponses(List.of());

    assertThat(result).isEmpty();
    verifyNoInteractions(fieldChangeMapper);
  }

  @Test
  @DisplayName("should map each change and preserve order")
  void shouldMapEachChangeAndPreserveOrder() {
    FieldChange first = fieldChange("status", FieldType.ENUM, "ACTIVE", "INACTIVE");
    FieldChange second = fieldChange("name", FieldType.STRING, "Alice", "Bob");

    FieldChangeResponse firstResponse = response("status");
    FieldChangeResponse secondResponse = response("name");

    when(fieldChangeMapper.toFieldChangeResponse(first)).thenReturn(firstResponse);
    when(fieldChangeMapper.toFieldChangeResponse(second)).thenReturn(secondResponse);

    List<FieldChangeResponse> result = service.toResponses(List.of(first, second));

    assertThat(result).containsExactly(firstResponse, secondResponse);
    verify(fieldChangeMapper).toFieldChangeResponse(first);
    verify(fieldChangeMapper).toFieldChangeResponse(second);
  }

  private static FieldChange fieldChange(
      String fieldName, FieldType fieldType, String newValue, String oldValue) {
    return FieldChange.builder()
        .fieldName(fieldName)
        .fieldType(fieldType)
        .newValue(newValue)
        .oldValue(oldValue)
        .build();
  }

  private static FieldChangeResponse response(String fieldName) {
    return new FieldChangeResponse(null, fieldName, null, null, null, null);
  }
}
