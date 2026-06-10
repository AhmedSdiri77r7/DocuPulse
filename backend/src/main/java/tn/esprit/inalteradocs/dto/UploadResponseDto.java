package tn.esprit.inalteradocs.dto;

import lombok.Builder;

@Builder
public record UploadResponseDto(
        Long id,
        String status,
        String sourceFilename,
        String sourceMimeType,
        String detectedLanguage,
        String generatedTitle,
        String generatedSummary
) {}