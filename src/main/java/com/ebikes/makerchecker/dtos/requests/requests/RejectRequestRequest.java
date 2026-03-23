package com.ebikes.makerchecker.dtos.requests.requests;

import java.io.Serializable;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectRequestRequest(
    @NotBlank(message = "Rejection reason is required") @Size(max = 1000, message = "Reason must not exceed 1000 characters") String reason)
    implements Serializable {}
