package tn.esprit.inalteradocs.repository;

import tn.esprit.inalteradocs.domain.DocumentIntake;
import tn.esprit.inalteradocs.domain.IntakeStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DocumentIntakeRepository extends JpaRepository<DocumentIntake, Long> {

    Optional<DocumentIntake> findBySourceSha256(String sourceSha256);

    List<DocumentIntake> findByStatusOrderByCreatedAtDesc(IntakeStatus status);

    List<DocumentIntake> findAllByOrderByCreatedAtDesc();
}