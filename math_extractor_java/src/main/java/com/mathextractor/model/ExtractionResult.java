package com.mathextractor.model;

import java.util.List;

public class ExtractionResult {
    private boolean success;
    private String filename;
    private String error;
    private int totalPages;
    private int mathCount;
    private long totalChars;
    private String rawPreview;
    private List<MathExpression> expressions;

    public ExtractionResult() {}

    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }
    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }
    public int getMathCount() { return mathCount; }
    public void setMathCount(int mathCount) { this.mathCount = mathCount; }
    public long getTotalChars() { return totalChars; }
    public void setTotalChars(long totalChars) { this.totalChars = totalChars; }
    public String getRawPreview() { return rawPreview; }
    public void setRawPreview(String rawPreview) { this.rawPreview = rawPreview; }
    public List<MathExpression> getExpressions() { return expressions; }
    public void setExpressions(List<MathExpression> expressions) { this.expressions = expressions; }
}