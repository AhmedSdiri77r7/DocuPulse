package tn.esprit.inalteradocs.service.impl;

import tn.esprit.inalteradocs.service.LanguageDetectionService;
import org.springframework.stereotype.Service;

@Service
public class LanguageDetectionServiceImpl implements LanguageDetectionService {

    @Override
    public String detectLanguageGroup(String text) {
        if (text == null || text.isBlank()) return "other";

        String t = text.toLowerCase();
        int scoreFr = 0;
        String[] frMarkers = {" le ", " la ", " les ", " des ", " une ", " un ", " et ", " est ", " dans ", " pour "};
        for (String m : frMarkers) {
            if (t.contains(m)) scoreFr++;
        }
        return scoreFr >= 3 ? "fr" : "other";
    }
}