package tn.esprit.inalteradocs.dto;

import lombok.Builder;

@Builder
public record RegenerateFieldResponseDto(
        Long intakeId,
        String field,
        String value
) {}