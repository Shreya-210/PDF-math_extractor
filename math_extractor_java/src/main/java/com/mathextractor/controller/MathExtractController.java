package com.mathextractor.controller;

import com.mathextractor.model.ExtractionResult;
import com.mathextractor.service.PdfService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

@RestController
@CrossOrigin(origins = "*")
public class MathExtractController {

    private static final Logger log = Logger.getLogger(MathExtractController.class.getName());
    private final PdfService pdfService;

    public MathExtractController(PdfService pdfService) {
        this.pdfService = pdfService;
    }

    @PostMapping(
        value = "/upload",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ExtractionResult> upload(
            @RequestParam("file") MultipartFile file) {

        if (file == null || file.isEmpty()) {
            ExtractionResult result = new ExtractionResult();
            result.setSuccess(false);
            result.setError("No file provided");
            return ResponseEntity.badRequest().body(result);
        }

        String originalName = file.getOriginalFilename() != null
            ? file.getOriginalFilename().toLowerCase() : "";
        String contentType = file.getContentType() != null
            ? file.getContentType() : "";

        boolean isPdf = originalName.endsWith(".pdf")
                     || contentType.equals("application/pdf");

        if (!isPdf) {
            ExtractionResult result = new ExtractionResult();
            result.setSuccess(false);
            result.setError("Only PDF files are accepted");
            return ResponseEntity.badRequest().body(result);
        }

        log.info("Upload received: " + originalName);
        ExtractionResult result = pdfService.extractFromPdf(file);
        HttpStatus status = result.isSuccess() ? HttpStatus.OK : HttpStatus.INTERNAL_SERVER_ERROR;
        return ResponseEntity.status(status).body(result);
    }

    @GetMapping(value = "/health", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "ok");
        response.put("service", "math-extractor-java");
        return ResponseEntity.ok(response);
    }
}