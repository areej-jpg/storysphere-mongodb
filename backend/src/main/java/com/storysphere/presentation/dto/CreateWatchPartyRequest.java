package com.storysphere.presentation.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record CreateWatchPartyRequest(
        @NotBlank @Size(max = 160) String movieTitle,
        @Size(max = 2000) String description,
        @NotNull @Future Instant startsAt
) {
}
