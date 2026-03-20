package com.mathextractor.service;

import com.mathextractor.model.ExtractionResult;
import com.mathextractor.model.MathExpression;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;

@Service
public class PdfService {

    private static final Logger log = Logger.getLogger(PdfService.class.getName());
    private final MathExtractionService mathService;

    public PdfService(MathExtractionService mathService) {
        this.mathService = mathService;
    }

    public ExtractionResult extractFromPdf(MultipartFile file) {
        String filename = file.getOriginalFilename();
        log.info("Processing file: " + filename);

        try {
            byte[] bytes = file.getBytes();

            try (PDDocument document = Loader.loadPDF(bytes)) {
                int totalPages = document.getNumberOfPages();
                log.info("PDF has " + totalPages + " page(s)");

                PDFTextStripper stripper = new PDFTextStripper();
                StringBuilder allText = new StringBuilder();

                for (int p = 1; p <= totalPages; p++) {
                    stripper.setStartPage(p);
                    stripper.setEndPage(p);
                    String pageText = stripper.getText(document);
                    allText.append(pageText).append("\n");
                }

                String combined = allText.toString();
                long totalChars = combined.length();

                List<MathExpression> expressions = mathService.extractMath(combined);
                log.info("Found " + expressions.size() + " expression(s)");

                String preview = combined.length() > 500
                    ? combined.substring(0, 500) : combined;

                ExtractionResult result = new ExtractionResult();
                result.setSuccess(true);
                result.setFilename(filename);
                result.setTotalPages(totalPages);
                result.setMathCount(expressions.size());
                result.setTotalChars(totalChars);
                result.setRawPreview(preview);
                result.setExpressions(expressions);
                return result;
            }

        } catch (IOException e) {
            log.severe("PDF processing failed: " + e.getMessage());
            ExtractionResult result = new ExtractionResult();
            result.setSuccess(false);
            result.setFilename(filename);
            result.setError("Failed to process PDF: " + e.getMessage());
            return result;
        }
    }
}