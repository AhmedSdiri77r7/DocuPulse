package tn.esprit.inalteradocs.service;

public interface PdfParseService {
    String extractTextFromPdf(String filePath);
    String toHtml(String rawText);
}