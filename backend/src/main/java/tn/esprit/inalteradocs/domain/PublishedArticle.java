package tn.esprit.inalteradocs.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "published_article")
public class PublishedArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 191)
    private String slug;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String summary;

    @Column(name = "body_html", nullable = false, columnDefinition = "LONGTEXT")
    private String bodyHtml;

    @Column(nullable = false, length = 20)
    private String language; // fr | other minimum

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_intake_id", nullable = false, unique = true)
    private DocumentIntake sourceIntake;

    @Column(name = "published_at", nullable = false)
    private LocalDateTime publishedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public PublishedArticle() {
    }

    public PublishedArticle(Long id,
                            String slug,
                            String title,
                            String summary,
                            String bodyHtml,
                            String language,
                            DocumentIntake sourceIntake,
                            LocalDateTime publishedAt,
                            LocalDateTime createdAt) {
        this.id = id;
        this.slug = slug;
        this.title = title;
        this.summary = summary;
        this.bodyHtml = bodyHtml;
        this.language = language;
        this.sourceIntake = sourceIntake;
        this.publishedAt = publishedAt;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getBodyHtml() {
        return bodyHtml;
    }

    public void setBodyHtml(String bodyHtml) {
        this.bodyHtml = bodyHtml;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public DocumentIntake getSourceIntake() {
        return sourceIntake;
    }

    public void setSourceIntake(DocumentIntake sourceIntake) {
        this.sourceIntake = sourceIntake;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}