package tn.esprit.inalteradocs.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "document_intake")
public class DocumentIntake {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private IntakeStatus status;

    @Column(name = "source_filename", nullable = false, length = 255)
    private String sourceFilename;

    @Column(name = "source_mime_type", nullable = false, length = 100)
    private String sourceMimeType;

    @Column(name = "source_storage_key", nullable = false, length = 500)
    private String sourceStorageKey;

    @Column(name = "source_sha256", nullable = false, unique = true, columnDefinition = "CHAR(64)")
    private String sourceSha256;

    @Column(name = "generated_title", length = 500)
    private String generatedTitle;

    @Column(name = "generated_summary", columnDefinition = "TEXT")
    private String generatedSummary;

    @Column(name = "generated_body_html", columnDefinition = "LONGTEXT")
    private String generatedBodyHtml;

    @Column(name = "detected_language", length = 20)
    private String detectedLanguage;

    @Column(name = "edited_title", length = 500)
    private String editedTitle;

    @Column(name = "edited_summary", columnDefinition = "TEXT")
    private String editedSummary;

    @Column(name = "edited_body_html", columnDefinition = "LONGTEXT")
    private String editedBodyHtml;

    @Column(name = "edited_language", length = 20)
    private String editedLanguage;

    @Column(name = "parser_version", length = 50)
    private String parserVersion;

    @Column(name = "parse_warnings", columnDefinition = "TEXT")
    private String parseWarnings;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "published_article_id")
    private PublishedArticle publishedArticle;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public DocumentIntake() {
    }

    public DocumentIntake(Long id,
                          IntakeStatus status,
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
                          PublishedArticle publishedArticle,
                          LocalDateTime createdAt,
                          LocalDateTime updatedAt) {
        this.id = id;
        this.status = status;
        this.sourceFilename = sourceFilename;
        this.sourceMimeType = sourceMimeType;
        this.sourceStorageKey = sourceStorageKey;
        this.sourceSha256 = sourceSha256;
        this.generatedTitle = generatedTitle;
        this.generatedSummary = generatedSummary;
        this.generatedBodyHtml = generatedBodyHtml;
        this.detectedLanguage = detectedLanguage;
        this.editedTitle = editedTitle;
        this.editedSummary = editedSummary;
        this.editedBodyHtml = editedBodyHtml;
        this.editedLanguage = editedLanguage;
        this.parserVersion = parserVersion;
        this.parseWarnings = parseWarnings;
        this.publishedArticle = publishedArticle;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public IntakeStatus getStatus() {
        return status;
    }

    public void setStatus(IntakeStatus status) {
        this.status = status;
    }

    public String getSourceFilename() {
        return sourceFilename;
    }

    public void setSourceFilename(String sourceFilename) {
        this.sourceFilename = sourceFilename;
    }

    public String getSourceMimeType() {
        return sourceMimeType;
    }

    public void setSourceMimeType(String sourceMimeType) {
        this.sourceMimeType = sourceMimeType;
    }

    public String getSourceStorageKey() {
        return sourceStorageKey;
    }

    public void setSourceStorageKey(String sourceStorageKey) {
        this.sourceStorageKey = sourceStorageKey;
    }

    public String getSourceSha256() {
        return sourceSha256;
    }

    public void setSourceSha256(String sourceSha256) {
        this.sourceSha256 = sourceSha256;
    }

    public String getGeneratedTitle() {
        return generatedTitle;
    }

    public void setGeneratedTitle(String generatedTitle) {
        this.generatedTitle = generatedTitle;
    }

    public String getGeneratedSummary() {
        return generatedSummary;
    }

    public void setGeneratedSummary(String generatedSummary) {
        this.generatedSummary = generatedSummary;
    }

    public String getGeneratedBodyHtml() {
        return generatedBodyHtml;
    }

    public void setGeneratedBodyHtml(String generatedBodyHtml) {
        this.generatedBodyHtml = generatedBodyHtml;
    }

    public String getDetectedLanguage() {
        return detectedLanguage;
    }

    public void setDetectedLanguage(String detectedLanguage) {
        this.detectedLanguage = detectedLanguage;
    }

    public String getEditedTitle() {
        return editedTitle;
    }

    public void setEditedTitle(String editedTitle) {
        this.editedTitle = editedTitle;
    }

    public String getEditedSummary() {
        return editedSummary;
    }

    public void setEditedSummary(String editedSummary) {
        this.editedSummary = editedSummary;
    }

    public String getEditedBodyHtml() {
        return editedBodyHtml;
    }

    public void setEditedBodyHtml(String editedBodyHtml) {
        this.editedBodyHtml = editedBodyHtml;
    }

    public String getEditedLanguage() {
        return editedLanguage;
    }

    public void setEditedLanguage(String editedLanguage) {
        this.editedLanguage = editedLanguage;
    }

    public String getParserVersion() {
        return parserVersion;
    }

    public void setParserVersion(String parserVersion) {
        this.parserVersion = parserVersion;
    }

    public String getParseWarnings() {
        return parseWarnings;
    }

    public void setParseWarnings(String parseWarnings) {
        this.parseWarnings = parseWarnings;
    }

    public PublishedArticle getPublishedArticle() {
        return publishedArticle;
    }

    public void setPublishedArticle(PublishedArticle publishedArticle) {
        this.publishedArticle = publishedArticle;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}