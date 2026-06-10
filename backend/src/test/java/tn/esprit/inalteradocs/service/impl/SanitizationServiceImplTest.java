package tn.esprit.inalteradocs.service.impl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SanitizationServiceImplTest {

    private final SanitizationServiceImpl service = new SanitizationServiceImpl();

    @Test
    void sanitizeHtml_removesScriptsAndUnsafeAttributes() {
        String input = "<h2>Titre</h2><p>Texte</p><script>alert('x')</script>"
                + "<a href=\"javascript:alert('x')\" onclick=\"steal()\">Link</a>";

        String output = service.sanitizeHtml(input);

        assertTrue(output.contains("<h2>Titre</h2>"));
        assertTrue(output.contains("<p>Texte</p>"));
        assertFalse(output.toLowerCase().contains("<script"));
        assertFalse(output.toLowerCase().contains("onclick"));
        assertFalse(output.toLowerCase().contains("javascript:"));
    }
}
