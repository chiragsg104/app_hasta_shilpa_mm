package com.trendpilot.backend.model;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record AssistantRequest(
        @NotBlank(message = "message is required") String message,
        List<String> interests
) {
}
