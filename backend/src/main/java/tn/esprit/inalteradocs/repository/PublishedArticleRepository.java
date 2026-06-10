package tn.esprit.inalteradocs.repository;

import tn.esprit.inalteradocs.domain.PublishedArticle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PublishedArticleRepository extends JpaRepository<PublishedArticle, Long> {

    Optional<PublishedArticle> findBySlug(String slug);

    List<PublishedArticle> findByLanguageOrderByPublishedAtDesc(String language);

    List<PublishedArticle> findByLanguageNotOrderByPublishedAtDesc(String language);

    List<PublishedArticle> findAllByOrderByPublishedAtDesc();
}