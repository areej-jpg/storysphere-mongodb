package com.storysphere.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateLibraryRequest(
        @NotBlank @Size(max = 80) String name,
        @Size(max = 500) String description,
        boolean isPublic
) {
}
