package tn.esprit.inalteradocs.dto;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record IntakeDetailDto(
        Long id,
        String status,
        String sourceFilename,
        String sourceMimeType,
        String sourceStorageKey,
        String sourceSha256,

        String generatedTitle,
        String generatedSummary,
        String generatedBodyHtml,
        String detectedLanguage,

        String editedTitle,
        String editedSummary,
        String editedBodyHtml,
        String editedLanguage,

        String parserVersion,
        String parseWarnings,

        Long publishedArticleId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}