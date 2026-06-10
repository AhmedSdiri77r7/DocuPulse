CREATE TABLE IF NOT EXISTS document_intake (
    id BIGINT NOT NULL AUTO_INCREMENT,
    status VARCHAR(20) NOT NULL,
    source_filename VARCHAR(255) NOT NULL,
    source_mime_type VARCHAR(100) NOT NULL,
    source_storage_key VARCHAR(500) NOT NULL,
    source_sha256 CHAR(64) NOT NULL,
    generated_title VARCHAR(500),
    generated_summary TEXT,
    generated_body_html LONGTEXT,
    detected_language VARCHAR(20),
    edited_title VARCHAR(500),
    edited_summary TEXT,
    edited_body_html LONGTEXT,
    edited_language VARCHAR(20),
    parser_version VARCHAR(50),
    parse_warnings TEXT,
    published_article_id BIGINT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_document_intake_source_sha256 (source_sha256)
);

CREATE TABLE IF NOT EXISTS published_article (
    id BIGINT NOT NULL AUTO_INCREMENT,
    slug VARCHAR(191) NOT NULL,
    title VARCHAR(500) NOT NULL,
    summary TEXT NOT NULL,
    body_html LONGTEXT NOT NULL,
    language VARCHAR(20) NOT NULL,
    source_intake_id BIGINT NOT NULL,
    published_at DATETIME(6) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_published_article_slug (slug),
    UNIQUE KEY uk_published_article_source_intake_id (source_intake_id),
    CONSTRAINT fk_published_article_source_intake
        FOREIGN KEY (source_intake_id) REFERENCES document_intake (id)
);

ALTER TABLE document_intake
    ADD CONSTRAINT fk_document_intake_published_article
    FOREIGN KEY (published_article_id) REFERENCES published_article (id);
