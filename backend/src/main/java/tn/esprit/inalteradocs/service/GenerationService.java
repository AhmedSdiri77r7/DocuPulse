package tn.esprit.inalteradocs.service;

public interface GenerationService {
    String generateTitle(String rawText);
    String generateSummary(String rawText);
}