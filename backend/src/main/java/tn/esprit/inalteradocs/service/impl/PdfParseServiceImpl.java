package tn.esprit.inalteradocs.service.impl;

import tn.esprit.inalteradocs.service.PdfParseService;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
public class PdfParseServiceImpl implements PdfParseService {

    @Override
    public String extractTextFromPdf(String filePath) {
        try (PDDocument document = Loader.loadPDF(new File(filePath))) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse PDF", e);
        }
    }

    @Override
    public String toHtml(String rawText) {
        if (rawText == null || rawText.isBlank()) return "<p></p>";

        StringBuilder sb = new StringBuilder();
        String[] blocks = rawText.split("\\R\\s*\\R"); // paragraph split

        for (String block : blocks) {
            String p = block.trim();
            if (p.isBlank()) continue;

            // very simple heading heuristic
            if (p.length() < 90 && p.equals(p.toUpperCase()) && p.matches(".*[A-Z].*")) {
                sb.append("<h2>").append(escapeHtml(p)).append("</h2>");
            } else {
                sb.append("<p>").append(escapeHtml(p).replace("\n", "<br/>")).append("</p>");
            }
        }
        return sb.toString();
    }

    private String escapeHtml(String s) {
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}