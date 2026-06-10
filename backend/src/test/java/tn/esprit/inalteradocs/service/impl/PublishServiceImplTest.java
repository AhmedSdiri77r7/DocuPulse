package tn.esprit.inalteradocs.service.impl;

import tn.esprit.inalteradocs.domain.DocumentIntake;
import tn.esprit.inalteradocs.domain.IntakeStatus;
import tn.esprit.inalteradocs.domain.PublishedArticle;
import tn.esprit.inalteradocs.dto.PublishResponseDto;
import tn.esprit.inalteradocs.repository.DocumentIntakeRepository;
import tn.esprit.inalteradocs.repository.PublishedArticleRepository;
import tn.esprit.inalteradocs.service.SanitizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PublishServiceImplTest {

    @Mock
    private DocumentIntakeRepository intakeRepository;

    @Mock
    private PublishedArticleRepository articleRepository;

    @Mock
    private SanitizationService sanitizationService;

    private PublishServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new PublishServiceImpl(intakeRepository, articleRepository, sanitizationService);
    }

    @Test
    void publish_whenAlreadyPublished_returnsExistingArticleWithoutMutation() {
        PublishedArticle article = new PublishedArticle();
        article.setId(77L);
        article.setSlug("existing-article");
        article.setTitle("Existing");
        article.setSummary("Summary");
        article.setLanguage("fr");
        article.setPublishedAt(LocalDateTime.now());

        DocumentIntake intake = new DocumentIntake();
        intake.setId(10L);
        intake.setStatus(IntakeStatus.PUBLISHED);
        intake.setPublishedArticle(article);

        when(intakeRepository.findById(10L)).thenReturn(Optional.of(intake));

        PublishResponseDto result = service.publish(10L);

        assertEquals(77L, result.articleId());
        assertEquals("existing-article", result.slug());
        verify(articleRepository, never()).save(any(PublishedArticle.class));
        verify(intakeRepository, never()).save(any(DocumentIntake.class));
    }

    @Test
    void publish_whenAlreadyPublishedWithoutLinkedArticle_throws() {
        DocumentIntake intake = new DocumentIntake();
        intake.setId(11L);
        intake.setStatus(IntakeStatus.PUBLISHED);

        when(intakeRepository.findById(11L)).thenReturn(Optional.of(intake));

        assertThrows(IllegalStateException.class, () -> service.publish(11L));
        verify(articleRepository, never()).save(any(PublishedArticle.class));
        verify(intakeRepository, never()).save(any(DocumentIntake.class));
    }

    @Test
    void publish_sanitizesBodyBeforeSaving() {
        DocumentIntake intake = new DocumentIntake();
        intake.setId(12L);
        intake.setStatus(IntakeStatus.READY);
        intake.setGeneratedTitle("Titre test");
        intake.setGeneratedSummary("Resume test");
        intake.setGeneratedBodyHtml("<script>alert(1)</script><p>ok</p>");
        intake.setDetectedLanguage("fr");

        PublishedArticle saved = new PublishedArticle();
        saved.setId(90L);
        saved.setSlug("titre-test");
        saved.setTitle("Titre test");
        saved.setSummary("Resume test");
        saved.setLanguage("fr");
        saved.setPublishedAt(LocalDateTime.now());

        when(intakeRepository.findById(12L)).thenReturn(Optional.of(intake));
        when(sanitizationService.sanitizeHtml("<script>alert(1)</script><p>ok</p>"))
                .thenReturn("<p>ok</p>");
        when(articleRepository.findBySlug("titre-test")).thenReturn(Optional.empty());
        when(articleRepository.save(any(PublishedArticle.class))).thenReturn(saved);

        service.publish(12L);

        verify(sanitizationService).sanitizeHtml("<script>alert(1)</script><p>ok</p>");
        verify(articleRepository).save(any(PublishedArticle.class));
        verify(intakeRepository).save(any(DocumentIntake.class));
    }
}
