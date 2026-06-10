package tn.esprit.inalteradocs.dto;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record PublicArticleListItemDto(
        Long id,
        String slug,
        String title,
        String summary,
        String language,
        LocalDateTime publishedAt
) {}