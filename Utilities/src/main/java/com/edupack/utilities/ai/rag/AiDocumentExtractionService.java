package com.edupack.utilities.ai.rag;

import com.edupack.commons.exceptions.InvalidRequestException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Extracts plain text from supported document formats.
 *
 * <p>PDF uses PDFBox; DOCX is read directly from its OOXML package (no external
 * office dependency); plain text formats are read as UTF-8. HTML is stripped of
 * tags. Unknown types are rejected rather than sent to the model as binary.
 */
@Service
public class AiDocumentExtractionService {

    public String extract(String filename, byte[] bytes) {
        String name = filename == null ? "" : filename.toLowerCase(Locale.ROOT);
        String text;
        if (name.endsWith(".pdf")) {
            text = fromPdf(bytes);
        } else if (name.endsWith(".docx")) {
            text = fromDocx(bytes);
        } else if (name.endsWith(".txt") || name.endsWith(".md")
                || name.endsWith(".csv") || name.endsWith(".json")) {
            text = new String(bytes, StandardCharsets.UTF_8);
        } else if (name.endsWith(".html") || name.endsWith(".htm")) {
            text = stripMarkup(new String(bytes, StandardCharsets.UTF_8));
        } else {
            throw new InvalidRequestException(
                    "Unsupported document type. Supported: PDF, DOCX, TXT, MD, CSV, JSON, HTML.");
        }

        String normalized = normalise(text);
        if (normalized.isEmpty()) {
            throw new InvalidRequestException("No readable text was found in " + filename + ".");
        }
        return normalized;
    }

    private String fromPdf(byte[] bytes) {
        try (PDDocument document = PDDocument.load(bytes)) {
            return new PDFTextStripper().getText(document);
        } catch (IOException exception) {
            throw new InvalidRequestException("Could not read the PDF: " + exception.getMessage());
        }
    }

    private String fromDocx(byte[] bytes) {
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(bytes))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if ("word/document.xml".equals(entry.getName())) {
                    ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                    byte[] chunk = new byte[8192];
                    int read;
                    while ((read = zip.read(chunk)) != -1) {
                        buffer.write(chunk, 0, read);
                    }
                    String xml = buffer.toString(StandardCharsets.UTF_8);
                    xml = xml.replaceAll("</w:p>", "\n").replaceAll("<w:tab[^>]*/>", "\t");
                    return stripMarkup(xml);
                }
            }
        } catch (IOException exception) {
            throw new InvalidRequestException("Could not read the DOCX: " + exception.getMessage());
        }
        throw new InvalidRequestException("The DOCX file does not contain a readable document body.");
    }

    private String stripMarkup(String text) {
        return text
                .replaceAll("(?is)<(script|style)[^>]*>.*?</\\1>", " ")
                .replaceAll("(?s)<[^>]+>", " ")
                .replace("&nbsp;", " ")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'");
    }

    private String normalise(String text) {
        return text
                .replace("\r\n", "\n")
                .replace('\r', '\n')
                .replaceAll("[\\t\\x0B\\f]+", " ")
                .replaceAll(" +", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }
}
