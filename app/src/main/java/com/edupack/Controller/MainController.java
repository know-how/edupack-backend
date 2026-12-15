package com.edupack.Controller;


import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;


/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Controller
 * @Date 4/11/2022
 */

@RestController
@Tag(name ="System Files")
@RequestMapping("/v1/system-files")
public class MainController {
    /* Created by knowhow on 4/11/2022 */

    @Value("${upload.directory}") // from application.properties
    private String uploadDir;

    @GetMapping("/{filename}/{directory}")
    public ResponseEntity<byte[]> getResume(@PathVariable String filename , @PathVariable String directory) {
        try {
            Path base = Paths.get(uploadDir).toAbsolutePath().normalize();
            Path file = base.resolve(directory).resolve(filename).normalize();
            if (!file.startsWith(base)) {
                return ResponseEntity.notFound().build();
            }
            byte[] contents = Files.readAllBytes(file);
            String contentType = Files.probeContentType(file);
            MediaType mediaType = contentType != null
                    ? MediaType.parseMediaType(contentType)
                    : MediaType.APPLICATION_OCTET_STREAM;

            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .header("Content-Disposition", "inline; filename=\"" + filename + "\"")
                    .body(contents);
        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
 