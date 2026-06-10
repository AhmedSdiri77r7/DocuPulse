package tn.esprit.inalteradocs.service.impl;

import tn.esprit.inalteradocs.service.GenerationService;
import org.springframework.stereotype.Service;

@Service
public class GenerationServiceImpl implements GenerationService {

    @Override
    public String generateTitle(String rawText) {
        if (rawText == null || rawText.isBlank()) return "Document sans titre";

        String[] lines = rawText.split("\\R");
        for (String l : lines) {
            String line = l.trim();
            if (!line.isBlank() && line.length() >= 8 && line.length() <= 120) {
                return line;
            }
        }
        return "Document sans titre";
    }

    @Override
    public String generateSummary(String rawText) {
        if (rawText == null || rawText.isBlank()) return "Resume non disponible.";

        String cleaned = rawText.replaceAll("\\s+", " ").trim();
        if (cleaned.length() <= 280) return cleaned;

        return cleaned.substring(0, 277) + "...";
    }
}