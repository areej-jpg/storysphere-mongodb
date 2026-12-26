package com.storysphere.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record WatchPartyMessageRequest(
        @NotBlank @Size(max = 1000) String body
) {
}
