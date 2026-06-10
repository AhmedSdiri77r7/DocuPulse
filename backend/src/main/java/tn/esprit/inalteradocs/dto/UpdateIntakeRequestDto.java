package tn.esprit.inalteradocs.dto;

import jakarta.validation.constraints.Size;

public record UpdateIntakeRequestDto(
        @Size(max = 20) String language,
        @Size(max = 500) String title,
        String summary,
        String bodyHtml
) {}