package com.ebikes.makerchecker.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.ebikes.makerchecker.dtos.responses.api.PaginatedResponse;
import com.ebikes.makerchecker.enums.UserRole;
import com.ebikes.makerchecker.services.requests.RequestService;
import com.ebikes.makerchecker.support.fixtures.SecurityFixtures;
import com.ebikes.makerchecker.support.infrastructure.AbstractControllerTest;

@DisplayName("RequestController")
@WebMvcTest(RequestController.class)
class RequestControllerTest extends AbstractControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private RequestService requestService;

  @Nested
  @DisplayName("POST /requests/{id}/approve")
  class Approve {

    @Test
    @DisplayName("should return 204 when authenticated with CHECKER role")
    void shouldReturn204WhenAuthenticatedWithCheckerRole() throws Exception {
      mockMvc
          .perform(
              post("/requests/{id}/approve", UUID.randomUUID())
                  .with(SecurityFixtures.authenticatedJwt(UserRole.ORGANIZATION_CHECKER))
                  .contentType(MediaType.APPLICATION_JSON)
                  .content("{\"reason\": \"Looks good\"}"))
          .andExpect(status().isNoContent());

      verify(requestService).approve(any(), any());
    }

    @Test
    @DisplayName("should return 401 when unauthenticated")
    void shouldReturn401WhenUnauthenticated() throws Exception {
      mockMvc
          .perform(
              post("/requests/{id}/approve", UUID.randomUUID())
                  .with(anonymous())
                  .contentType(MediaType.APPLICATION_JSON)
                  .content("{\"reason\": \"Looks good\"}"))
          .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("should return 403 when authenticated without CHECKER role")
    void shouldReturn403WhenAuthenticatedWithoutCheckerRole() throws Exception {
      mockMvc
          .perform(
              post("/requests/{id}/approve", UUID.randomUUID())
                  .with(SecurityFixtures.authenticatedJwt(UserRole.ORGANIZATION_MAKER))
                  .contentType(MediaType.APPLICATION_JSON)
                  .content("{\"reason\": \"Looks good\"}"))
          .andExpect(status().isForbidden());
    }
  }

  @Nested
  @DisplayName("POST /requests/{id}/cancel")
  class Cancel {

    @Test
    @DisplayName("should return 204 when authenticated")
    void shouldReturn204WhenAuthenticated() throws Exception {
      mockMvc
          .perform(post("/requests/{id}/cancel", UUID.randomUUID()).with(authenticatedJwt()))
          .andExpect(status().isNoContent());

      verify(requestService).cancel(any());
    }

    @Test
    @DisplayName("should return 401 when unauthenticated")
    void shouldReturn401WhenUnauthenticated() throws Exception {
      mockMvc
          .perform(post("/requests/{id}/cancel", UUID.randomUUID()).with(anonymous()))
          .andExpect(status().isUnauthorized());
    }
  }

  @Nested
  @DisplayName("GET /requests/{id}/decision")
  class GetDecision {

    @Test
    @DisplayName("should return 200 when authenticated with READER role")
    void shouldReturn200WhenAuthenticatedWithReaderRole() throws Exception {
      when(requestService.getRequestDecision(any())).thenReturn(null);

      mockMvc
          .perform(
              get("/requests/{id}/decision", UUID.randomUUID())
                  .with(SecurityFixtures.authenticatedJwt(UserRole.ORGANIZATION_MAKER)))
          .andExpect(status().isOk());

      verify(requestService).getRequestDecision(any());
    }

    @Test
    @DisplayName("should return 401 when unauthenticated")
    void shouldReturn401WhenUnauthenticated() throws Exception {
      mockMvc
          .perform(get("/requests/{id}/decision", UUID.randomUUID()).with(anonymous()))
          .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("should return 403 when authenticated without READER role")
    void shouldReturn403WhenAuthenticatedWithoutReaderRole() throws Exception {
      mockMvc
          .perform(
              get("/requests/{id}/decision", UUID.randomUUID())
                  .with(SecurityFixtures.authenticatedJwt(UserRole.CUSTOMER)))
          .andExpect(status().isForbidden());
    }
  }

  @Nested
  @DisplayName("GET /requests/{id}/details")
  class GetDetails {

    @Test
    @DisplayName("should return 200 when authenticated with READER role")
    void shouldReturn200WhenAuthenticatedWithReaderRole() throws Exception {
      when(requestService.getRequestDetails(any())).thenReturn(null);

      mockMvc
          .perform(
              get("/requests/{id}/details", UUID.randomUUID())
                  .with(SecurityFixtures.authenticatedJwt(UserRole.ORGANIZATION_MAKER)))
          .andExpect(status().isOk());

      verify(requestService).getRequestDetails(any());
    }

    @Test
    @DisplayName("should return 401 when unauthenticated")
    void shouldReturn401WhenUnauthenticated() throws Exception {
      mockMvc
          .perform(get("/requests/{id}/details", UUID.randomUUID()).with(anonymous()))
          .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("should return 403 when authenticated without READER role")
    void shouldReturn403WhenAuthenticatedWithoutReaderRole() throws Exception {
      mockMvc
          .perform(
              get("/requests/{id}/details", UUID.randomUUID())
                  .with(SecurityFixtures.authenticatedJwt(UserRole.CUSTOMER)))
          .andExpect(status().isForbidden());
    }
  }

  @Nested
  @DisplayName("GET /requests/{id}/field-changes")
  class GetFieldChanges {

    @Test
    @DisplayName("should return 200 when authenticated with READER role")
    void shouldReturn200WhenAuthenticatedWithReaderRole() throws Exception {
      when(requestService.getRequestFieldChanges(any())).thenReturn(List.of());

      mockMvc
          .perform(
              get("/requests/{id}/field-changes", UUID.randomUUID())
                  .with(SecurityFixtures.authenticatedJwt(UserRole.ORGANIZATION_MAKER)))
          .andExpect(status().isOk());

      verify(requestService).getRequestFieldChanges(any());
    }

    @Test
    @DisplayName("should return 401 when unauthenticated")
    void shouldReturn401WhenUnauthenticated() throws Exception {
      mockMvc
          .perform(get("/requests/{id}/field-changes", UUID.randomUUID()).with(anonymous()))
          .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("should return 403 when authenticated without READER role")
    void shouldReturn403WhenAuthenticatedWithoutReaderRole() throws Exception {
      mockMvc
          .perform(
              get("/requests/{id}/field-changes", UUID.randomUUID())
                  .with(SecurityFixtures.authenticatedJwt(UserRole.CUSTOMER)))
          .andExpect(status().isForbidden());
    }
  }

  @Nested
  @DisplayName("POST /requests/{id}/reject")
  class Reject {

    @Test
    @DisplayName("should return 204 when authenticated with CHECKER role")
    void shouldReturn204WhenAuthenticatedWithCheckerRole() throws Exception {
      mockMvc
          .perform(
              post("/requests/{id}/reject", UUID.randomUUID())
                  .with(SecurityFixtures.authenticatedJwt(UserRole.ORGANIZATION_CHECKER))
                  .contentType(MediaType.APPLICATION_JSON)
                  .content("{\"reason\": \"Does not meet policy\"}"))
          .andExpect(status().isNoContent());

      verify(requestService).reject(any(), any());
    }

    @Test
    @DisplayName("should return 400 when reason is blank")
    void shouldReturn400WhenReasonIsBlank() throws Exception {
      mockMvc
          .perform(
              post("/requests/{id}/reject", UUID.randomUUID())
                  .with(SecurityFixtures.authenticatedJwt(UserRole.ORGANIZATION_CHECKER))
                  .contentType(MediaType.APPLICATION_JSON)
                  .content("{\"reason\": \"\"}"))
          .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("should return 401 when unauthenticated")
    void shouldReturn401WhenUnauthenticated() throws Exception {
      mockMvc
          .perform(
              post("/requests/{id}/reject", UUID.randomUUID())
                  .with(anonymous())
                  .contentType(MediaType.APPLICATION_JSON)
                  .content("{\"reason\": \"Does not meet policy\"}"))
          .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("should return 403 when authenticated without CHECKER role")
    void shouldReturn403WhenAuthenticatedWithoutCheckerRole() throws Exception {
      mockMvc
          .perform(
              post("/requests/{id}/reject", UUID.randomUUID())
                  .with(SecurityFixtures.authenticatedJwt(UserRole.ORGANIZATION_MAKER))
                  .contentType(MediaType.APPLICATION_JSON)
                  .content("{\"reason\": \"Does not meet policy\"}"))
          .andExpect(status().isForbidden());
    }
  }

  @Nested
  @DisplayName("GET /requests")
  class Search {

    @Test
    @DisplayName("should return 200 when authenticated with READER role")
    void shouldReturn200WhenAuthenticatedWithReaderRole() throws Exception {
      when(requestService.search(any()))
          .thenReturn(PaginatedResponse.from("Maker-checker requests retrieved.", Page.empty()));

      mockMvc
          .perform(
              get("/requests").with(SecurityFixtures.authenticatedJwt(UserRole.ORGANIZATION_MAKER)))
          .andExpect(status().isOk());

      verify(requestService).search(any());
    }

    @Test
    @DisplayName("should return 401 when unauthenticated")
    void shouldReturn401WhenUnauthenticated() throws Exception {
      mockMvc.perform(get("/requests").with(anonymous())).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("should return 403 when authenticated without READER role")
    void shouldReturn403WhenAuthenticatedWithoutReaderRole() throws Exception {
      mockMvc
          .perform(get("/requests").with(SecurityFixtures.authenticatedJwt(UserRole.CUSTOMER)))
          .andExpect(status().isForbidden());
    }
  }
}
