package com.edupack.documents;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Public streaming endpoint for generated/seed documents. Supports HTTP Range
 * requests so browsers can stream PDFs, images and media progressively.
 */
@RestController
@RequiredArgsConstructor
public class SeedDocumentController {

    private final SimplePdfService pdfService;
    private final Map<String, byte[]> cache = new ConcurrentHashMap<>();

    @GetMapping("/seed/docs/**")
    public ResponseEntity<byte[]> document(HttpServletRequest request,
                                           @org.springframework.web.bind.annotation.RequestHeader(value = "Range", required = false) String range) {
        String uri = request.getRequestURI();
        int idx = uri.indexOf("/seed/docs/");
        String path = idx >= 0 ? URLDecoder.decode(uri.substring(idx + "/seed/docs/".length()), StandardCharsets.UTF_8) : "document.pdf";
        if (path.isBlank() || path.contains("..")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        byte[] data = cache.computeIfAbsent(path, this::generate);
        String lower = path.toLowerCase();
        MediaType type = lower.endsWith(".pdf") ? MediaType.APPLICATION_PDF
                : lower.endsWith(".png") ? MediaType.IMAGE_PNG
                : lower.endsWith(".svg") ? MediaType.valueOf("image/svg+xml")
                : MediaType.TEXT_PLAIN;
        byte[] body = data;
        HttpStatus status = HttpStatus.OK;
        long start = 0;
        long end = data.length - 1;
        if (range != null && range.startsWith("bytes=")) {
            String[] parts = range.substring(6).split("-", -1);
            try {
                if (!parts[0].isBlank()) start = Long.parseLong(parts[0]);
                if (parts.length > 1 && !parts[1].isBlank()) end = Math.min(data.length - 1, Long.parseLong(parts[1]));
            } catch (NumberFormatException ignored) { }
            if (start < 0 || start >= data.length || end < start) {
                return ResponseEntity.status(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE)
                        .header(HttpHeaders.CONTENT_RANGE, "bytes */" + data.length).build();
            }
            int len = (int) (end - start + 1);
            body = new byte[len];
            System.arraycopy(data, (int) start, body, 0, len);
            status = HttpStatus.PARTIAL_CONTENT;
        }
        String fileName = path.substring(path.lastIndexOf('/') + 1);
        ResponseEntity.BodyBuilder builder = ResponseEntity.status(status)
                .contentType(type)
                .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName.replace("\"", "") + "\"");
        if (status == HttpStatus.PARTIAL_CONTENT) {
            builder.header(HttpHeaders.CONTENT_RANGE, "bytes " + start + "-" + end + "/" + data.length);
        }
        return builder.body(body);
    }

    private byte[] generate(String path) {
        String lower = path.toLowerCase();
        String name = path.substring(path.lastIndexOf('/') + 1);
        if (lower.endsWith(".pdf")) {
            List<String> lines = new ArrayList<>();
            lines.add("This is a generated preview document for: " + name);
            lines.add("Document path: /seed/docs/" + path);
            lines.add("");
            lines.add("Edupack Document Viewer supports progressive page streaming for PDF files.");
            lines.add("Use the Download button to save a copy of this document.");
            lines.add("");
            for (int i = 1; i <= 24; i++) {
                lines.add("Sample content line " + i + " - record details and supporting information for review.");
            }
            return pdfService.build("Uploaded Document Preview", lines);
        }
        if (lower.endsWith(".svg")) {
            return ("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"900\" height=\"500\"><rect width=\"100%\" height=\"100%\" fill=\"#0f172a\"/><text x=\"40\" y=\"80\" fill=\"#e2e8f0\" font-size=\"26\">" + escape(name) + "</text></svg>").getBytes(StandardCharsets.UTF_8);
        }
        return ("Edupack preview placeholder for " + path).getBytes(StandardCharsets.UTF_8);
    }

    private String escape(String value) {
        return value == null ? "" : value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
