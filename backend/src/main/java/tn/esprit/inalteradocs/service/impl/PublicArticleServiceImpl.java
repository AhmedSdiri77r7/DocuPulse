package tn.esprit.inalteradocs.service.impl;

import tn.esprit.inalteradocs.domain.PublishedArticle;
import tn.esprit.inalteradocs.dto.PublicArticleDetailDto;
import tn.esprit.inalteradocs.dto.PublicArticleListItemDto;
import tn.esprit.inalteradocs.repository.PublishedArticleRepository;
import tn.esprit.inalteradocs.service.PublicArticleService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PublicArticleServiceImpl implements PublicArticleService {

    private final PublishedArticleRepository articleRepository;

    public PublicArticleServiceImpl(PublishedArticleRepository articleRepository) {
        this.articleRepository = articleRepository;
    }

    @Override
    public List<PublicArticleListItemDto> list(String languageGroup) {
        List<PublishedArticle> articles;

        if ("fr".equalsIgnoreCase(languageGroup)) {
            articles = articleRepository.findByLanguageOrderByPublishedAtDesc("fr");
        } else if ("other".equalsIgnoreCase(languageGroup)) {
            articles = articleRepository.findByLanguageNotOrderByPublishedAtDesc("fr");
        } else {
            articles = articleRepository.findAllByOrderByPublishedAtDesc();
        }

        return articles.stream().map(this::toListItemDto).toList();
    }

    @Override
    public PublicArticleDetailDto detail(String slug) {
        PublishedArticle article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new IllegalArgumentException("Article not found: " + slug));

        return new PublicArticleDetailDto(
            article.getId(),
            article.getSlug(),
            article.getTitle(),
            article.getSummary(),
            article.getBodyHtml(),
            article.getLanguage(),
            article.getPublishedAt()
        );
    }

    private PublicArticleListItemDto toListItemDto(PublishedArticle a) {
        return new PublicArticleListItemDto(
            a.getId(),
            a.getSlug(),
            a.getTitle(),
            a.getSummary(),
            a.getLanguage(),
            a.getPublishedAt()
        );
    }
}