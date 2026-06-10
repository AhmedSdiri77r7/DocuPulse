package tn.esprit.inalteradocs.service.impl;

import tn.esprit.inalteradocs.domain.PublishedArticle;
import tn.esprit.inalteradocs.dto.PublicArticleListItemDto;
import tn.esprit.inalteradocs.repository.PublishedArticleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PublicArticleServiceImplTest {

    @Mock
    private PublishedArticleRepository articleRepository;

    private PublicArticleServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new PublicArticleServiceImpl(articleRepository);
    }

    @Test
    void list_withFrFilter_usesFrRepositoryQuery() {
        when(articleRepository.findByLanguageOrderByPublishedAtDesc("fr"))
                .thenReturn(List.of(article(1L, "slug-fr", "fr")));

        List<PublicArticleListItemDto> result = service.list("fr");

        assertEquals(1, result.size());
        assertEquals("fr", result.get(0).language());
        verify(articleRepository).findByLanguageOrderByPublishedAtDesc("fr");
    }

    @Test
    void list_withOtherFilter_usesNonFrRepositoryQuery() {
        when(articleRepository.findByLanguageNotOrderByPublishedAtDesc("fr"))
                .thenReturn(List.of(article(2L, "slug-en", "en")));

        List<PublicArticleListItemDto> result = service.list("other");

        assertEquals(1, result.size());
        assertEquals("en", result.get(0).language());
        verify(articleRepository).findByLanguageNotOrderByPublishedAtDesc("fr");
    }

    @Test
    void list_withoutFilter_returnsAll() {
        when(articleRepository.findAllByOrderByPublishedAtDesc())
                .thenReturn(List.of(article(3L, "slug-any", "fr")));

        List<PublicArticleListItemDto> result = service.list(null);

        assertEquals(1, result.size());
        verify(articleRepository).findAllByOrderByPublishedAtDesc();
    }

    private PublishedArticle article(Long id, String slug, String language) {
        PublishedArticle article = new PublishedArticle();
        article.setId(id);
        article.setSlug(slug);
        article.setTitle("Title");
        article.setSummary("Summary");
        article.setBodyHtml("<p>Body</p>");
        article.setLanguage(language);
        article.setPublishedAt(LocalDateTime.now());
        return article;
    }
}
