package tn.esprit.inalteradocs.service.impl;

import tn.esprit.inalteradocs.domain.DocumentIntake;
import tn.esprit.inalteradocs.domain.IntakeStatus;
import tn.esprit.inalteradocs.domain.PublishedArticle;
import tn.esprit.inalteradocs.dto.PublishResponseDto;
import tn.esprit.inalteradocs.repository.DocumentIntakeRepository;
import tn.esprit.inalteradocs.repository.PublishedArticleRepository;
import tn.esprit.inalteradocs.service.PublishService;
import tn.esprit.inalteradocs.service.SanitizationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class PublishServiceImpl implements PublishService {

    private final DocumentIntakeRepository intakeRepository;
    private final PublishedArticleRepository articleRepository;
    private final SanitizationService sanitizationService;

    public PublishServiceImpl(DocumentIntakeRepository intakeRepository,
                              PublishedArticleRepository articleRepository,
                              SanitizationService sanitizationService) {
        this.intakeRepository = intakeRepository;
        this.articleRepository = articleRepository;
        this.sanitizationService = sanitizationService;
    }

    @Override
    @Transactional
    public PublishResponseDto publish(Long intakeId) {
        DocumentIntake intake = intakeRepository.findById(intakeId)
                .orElseThrow(() -> new IllegalArgumentException("Intake not found: " + intakeId));

        if (intake.getStatus() == IntakeStatus.PUBLISHED) {
            if (intake.getPublishedArticle() != null) {
                return toPublishResponse(intake.getPublishedArticle());
            }
            throw new IllegalStateException("Already published but linked article is missing");
        }

        String finalTitle = pick(intake.getEditedTitle(), intake.getGeneratedTitle(), "Document sans titre");
        String finalSummary = pick(intake.getEditedSummary(), intake.getGeneratedSummary(), "Resume non disponible.");
        String finalBody = pick(intake.getEditedBodyHtml(), intake.getGeneratedBodyHtml(), "<p></p>");
        String finalLanguage = normalizeLanguage(pick(intake.getEditedLanguage(), intake.getDetectedLanguage(), "other"));

        finalBody = sanitizationService.sanitizeHtml(finalBody);

        String slug = uniqueSlug(slugify(finalTitle));

        PublishedArticle article = new PublishedArticle();
        article.setSlug(slug);
        article.setTitle(finalTitle);
        article.setSummary(finalSummary);
        article.setBodyHtml(finalBody);
        article.setLanguage(finalLanguage);
        article.setSourceIntake(intake);
        article.setPublishedAt(LocalDateTime.now());

        PublishedArticle savedArticle = articleRepository.save(article);

        intake.setPublishedArticle(savedArticle);
        intake.setStatus(IntakeStatus.PUBLISHED);
        intakeRepository.save(intake);

        return toPublishResponse(savedArticle);
    }

    private PublishResponseDto toPublishResponse(PublishedArticle article) {
        return new PublishResponseDto(
                article.getId(),
                article.getSlug(),
                article.getTitle(),
                article.getSummary(),
                article.getLanguage(),
                article.getPublishedAt()
        );
    }

    private String pick(String edited, String generated, String fallback) {
        if (edited != null && !edited.isBlank()) return edited.trim();
        if (generated != null && !generated.isBlank()) return generated.trim();
        return fallback;
    }

    private String normalizeLanguage(String language) {
        if (language == null) return "other";
        return "fr".equalsIgnoreCase(language.trim()) ? "fr" : "other";
    }

    private String slugify(String input) {
        String now = Normalizer.normalize(input == null ? "article" : input, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        if (now.isBlank()) now = "article";
        return now;
    }

    private String uniqueSlug(String base) {
        String slug = base;
        int i = 2;
        while (articleRepository.findBySlug(slug).isPresent()) {
            slug = base + "-" + i++;
        }
        return slug;
    }
}