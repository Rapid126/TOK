package com.example.system_zarzadzania_wydarzeniami.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/**
 * Serwis odpowiedzialny za generowanie prostych dokumentów PDF.
 * Tworzy pliki PDF z tytułem i wieloliniową treścią.
 */
@Service
public class PdfService {

    /**
     * Generuje prosty dokument PDF zawierający tytuł oraz treść tekstową.
     *
     * @param title   tytuł dokumentu, wyświetlany dużą czcionką na górze strony
     * @param content treść dokumentu, może zawierać wiele linii
     * @return tablica bajtów reprezentująca wygenerowany plik PDF
     * @throws RuntimeException jeśli wystąpi błąd podczas generowania PDF
     */
    public byte[] generateSimplePdf(String title, String content) {
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            try (InputStream fontStream = getClass().getResourceAsStream("/fonts/Roboto.ttf");
                 PDPageContentStream stream = new PDPageContentStream(document, page)) {

                PDType0Font font = PDType0Font.load(document, fontStream);

                // Tytuł
                stream.beginText();
                stream.setFont(font, 20);
                stream.newLineAtOffset(100, 750);
                stream.showText(title);
                stream.endText();

                // Treść podzielona na linie
                stream.beginText();
                stream.setFont(font, 14);
                stream.newLineAtOffset(100, 700);

                String[] lines = content.split("\n");
                float leading = 16;

                for (String line : lines) {
                    stream.showText(line);
                    stream.newLineAtOffset(0, -leading);
                }

                stream.endText();
            }

            document.save(out);
            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("PDF generation failed", e);
        }
    }
}
