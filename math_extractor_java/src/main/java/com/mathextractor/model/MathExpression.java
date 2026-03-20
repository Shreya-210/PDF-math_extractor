package com.mathextractor.model;

public class MathExpression {
    private String raw;
    private String latex;
    private String display;

    public MathExpression() {}

    public MathExpression(String raw, String latex, String display) {
        this.raw = raw;
        this.latex = latex;
        this.display = display;
    }

    public String getRaw() { return raw; }
    public void setRaw(String raw) { this.raw = raw; }
    public String getLatex() { return latex; }
    public void setLatex(String latex) { this.latex = latex; }
    public String getDisplay() { return display; }
    public void setDisplay(String display) { this.display = display; }
}