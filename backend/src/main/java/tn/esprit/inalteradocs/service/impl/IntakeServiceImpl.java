package tn.esprit.inalteradocs.service.impl;

import tn.esprit.inalteradocs.domain.DocumentIntake;
import tn.esprit.inalteradocs.domain.IntakeStatus;
import tn.esprit.inalteradocs.dto.*;
import tn.esprit.inalteradocs.repository.DocumentIntakeRepository;
import tn.esprit.inalteradocs.service.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

@Service
public class IntakeServiceImpl implements IntakeService {

    private final DocumentIntakeRepository intakeRepository;
    private final FileStorageService fileStorageService;
    private final PdfParseService pdfParseService;
    private final GenerationService generationService;
    private final LanguageDetectionService languageDetectionService;
    private final SanitizationService sanitizationService;

    public IntakeServiceImpl(DocumentIntakeRepository intakeRepository,
                             FileStorageService fileStorageService,
                             PdfParseService pdfParseService,
                             GenerationService generationService,
                             LanguageDetectionService languageDetectionService,
                             SanitizationService sanitizationService) {
        this.intakeRepository = intakeRepository;
        this.fileStorageService = fileStorageService;
        this.pdfParseService = pdfParseService;
        this.generationService = generationService;
        this.languageDetectionService = languageDetectionService;
        this.sanitizationService = sanitizationService;
    }

    @Value("${app.parser.version:v1}")
    private String parserVersion;

    @Value("${spring.servlet.multipart.max-file-size:20MB}")
    private String maxFileSizeLabel;

    private static final long MAX_UPLOAD_SIZE_BYTES = 20L * 1024L * 1024L;

    @Override
    public UploadResponseDto upload(MultipartFile file) {
        validateFile(file);

        String sha256 = fileStorageService.sha256(file);

        DocumentIntake existing = intakeRepository.findBySourceSha256(sha256).orElse(null);
        if (existing != null) {
            return new UploadResponseDto(
                existing.getId(),
                existing.getStatus().name(),
                existing.getSourceFilename(),
                existing.getSourceMimeType(),
                existing.getDetectedLanguage(),
                existing.getGeneratedTitle(),
                existing.getGeneratedSummary()
            );
        }

        String storageKey = fileStorageService.store(file);

        DocumentIntake intake = new DocumentIntake();
        intake.setStatus(IntakeStatus.UPLOADED);
        intake.setSourceFilename(file.getOriginalFilename() == null ? "unknown.pdf" : file.getOriginalFilename());
        intake.setSourceMimeType(file.getContentType() == null ? "application/octet-stream" : file.getContentType());
        intake.setSourceStorageKey(storageKey);
        intake.setSourceSha256(sha256);
        intake.setParserVersion(parserVersion);

        try {
            String rawText = pdfParseService.extractTextFromPdf(storageKey);
            String html = pdfParseService.toHtml(rawText);
            String safeHtml = sanitizationService.sanitizeHtml(html);

            intake.setGeneratedBodyHtml(safeHtml);
            intake.setGeneratedTitle(generationService.generateTitle(rawText));
            intake.setGeneratedSummary(generationService.generateSummary(rawText));
            intake.setDetectedLanguage(languageDetectionService.detectLanguageGroup(rawText));
            intake.setParseWarnings(null);
            intake.setStatus(IntakeStatus.PARSED);
        } catch (Exception e) {
            intake.setStatus(IntakeStatus.FAILED);
            intake.setParseWarnings(Optional.ofNullable(e.getMessage()).orElse("Parsing failed"));
        }

        DocumentIntake saved = intakeRepository.save(intake);

        return new UploadResponseDto(
            saved.getId(),
            saved.getStatus().name(),
            saved.getSourceFilename(),
            saved.getSourceMimeType(),
            saved.getDetectedLanguage(),
            saved.getGeneratedTitle(),
            saved.getGeneratedSummary()
        );
    }

    @Override
    public IntakeDetailDto getById(Long id) {
        return toDetailDto(findIntake(id));
    }

    @Override
    public IntakeDetailDto patch(Long id, UpdateIntakeRequestDto request) {
        DocumentIntake intake = findIntake(id);
        ensureNotPublished(intake);

        if (request.language() != null) intake.setEditedLanguage(request.language().trim().toLowerCase());
        if (request.title() != null) intake.setEditedTitle(request.title().trim());
        if (request.summary() != null) intake.setEditedSummary(request.summary().trim());
        if (request.bodyHtml() != null) intake.setEditedBodyHtml(sanitizationService.sanitizeHtml(request.bodyHtml()));

        return toDetailDto(intakeRepository.save(intake));
    }

    @Override
    public RegenerateFieldResponseDto regenerateTitle(Long id) {
        DocumentIntake intake = findIntake(id);
        ensureNotPublished(intake);

        String rawText = pdfParseService.extractTextFromPdf(intake.getSourceStorageKey());
        String title = generationService.generateTitle(rawText);

        intake.setGeneratedTitle(title);
        intake.setStatus(IntakeStatus.READY);
        intakeRepository.save(intake);

        return new RegenerateFieldResponseDto(id, "title", title);
    }

    @Override
    public RegenerateFieldResponseDto regenerateBody(Long id) {
        DocumentIntake intake = findIntake(id);
        ensureNotPublished(intake);

        String rawText = pdfParseService.extractTextFromPdf(intake.getSourceStorageKey());
        String html = pdfParseService.toHtml(rawText);
        String safeHtml = sanitizationService.sanitizeHtml(html);

        intake.setGeneratedBodyHtml(safeHtml);
        intake.setStatus(IntakeStatus.READY);
        intakeRepository.save(intake);

        return new RegenerateFieldResponseDto(id, "bodyHtml", safeHtml);
    }

    @Override
    public RegenerateFieldResponseDto regenerateSummary(Long id) {
        DocumentIntake intake = findIntake(id);
        ensureNotPublished(intake);

        String rawText = pdfParseService.extractTextFromPdf(intake.getSourceStorageKey());
        String summary = generationService.generateSummary(rawText);

        intake.setGeneratedSummary(summary);
        intake.setStatus(IntakeStatus.READY);
        intakeRepository.save(intake);

        return new RegenerateFieldResponseDto(id, "summary", summary);
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("File is required");

        if (file.getSize() > MAX_UPLOAD_SIZE_BYTES) {
            throw new IllegalArgumentException("File exceeds max allowed size (" + maxFileSizeLabel + ")");
        }

        String mime = file.getContentType();
        if (mime == null || !mime.equalsIgnoreCase("application/pdf")) {
            throw new IllegalArgumentException("Only PDF is accepted");
        }
    }

    private DocumentIntake findIntake(Long id) {
        return intakeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Intake not found: " + id));
    }

    private void ensureNotPublished(DocumentIntake intake) {
        if (intake.getStatus() == IntakeStatus.PUBLISHED) {
            throw new IllegalStateException("Published intake is immutable");
        }
    }

    private IntakeDetailDto toDetailDto(DocumentIntake i) {
        return new IntakeDetailDto(
            i.getId(),
            i.getStatus().name(),
            i.getSourceFilename(),
            i.getSourceMimeType(),
            i.getSourceStorageKey(),
            i.getSourceSha256(),
            i.getGeneratedTitle(),
            i.getGeneratedSummary(),
            i.getGeneratedBodyHtml(),
            i.getDetectedLanguage(),
            i.getEditedTitle(),
            i.getEditedSummary(),
            i.getEditedBodyHtml(),
            i.getEditedLanguage(),
            i.getParserVersion(),
            i.getParseWarnings(),
            i.getPublishedArticle() != null ? i.getPublishedArticle().getId() : null,
            i.getCreatedAt(),
            i.getUpdatedAt()
        );
    }
}