package tn.esprit.inalteradocs.dto;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record PublicArticleDetailDto(
        Long id,
        String slug,
        String title,
        String summary,
        String bodyHtml,
        String language,
        LocalDateTime publishedAt
) {}