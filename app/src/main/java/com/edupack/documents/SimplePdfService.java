package com.edupack.documents;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class SimplePdfService {

    public byte[] build(String title, List<String> lines) {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            List<String> content = new ArrayList<>();
            content.add(title == null ? "Edupack Document" : title);
            content.add("");
            if (lines != null) content.addAll(lines);

            int linesPerPage = 46;
            int index = 0;
            while (index < content.size()) {
                PDPage page = new PDPage(PDRectangle.A4);
                document.addPage(page);
                try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
                    stream.beginText();
                    stream.setLeading(15f);
                    stream.newLineAtOffset(50, 800);
                    stream.setFont(PDType1Font.HELVETICA_BOLD, 16);
                    stream.showText(safe(content.get(index++)));
                    stream.newLine();
                    stream.newLine();
                    stream.setFont(PDType1Font.HELVETICA, 10.5f);
                    int written = 2;
                    while (index < content.size() && written < linesPerPage) {
                        stream.showText(safe(content.get(index++)));
                        stream.newLine();
                        written++;
                    }
                    stream.endText();
                }
            }
            if (document.getNumberOfPages() == 0) {
                PDPage page = new PDPage(PDRectangle.A4);
                document.addPage(page);
                try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
                    stream.beginText();
                    stream.newLineAtOffset(50, 800);
                    stream.setFont(PDType1Font.HELVETICA, 12);
                    stream.showText(safe(title == null ? "Edupack Document" : title));
                    stream.endText();
                }
            }
            document.save(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Could not generate PDF: " + ex.getMessage(), ex);
        }
    }

    private String safe(String value) {
        if (value == null) return "";
        StringBuilder result = new StringBuilder();
        for (char ch : value.replace('\n', ' ').replace('\r', ' ').toCharArray()) {
            if (ch >= 32 && ch <= 126) result.append(ch);
            else if (ch == '\t') result.append("    ");
            else result.append('?');
        }
        String text = result.toString();
        return text.length() > 110 ? text.substring(0, 107) + "..." : text;
    }
}
