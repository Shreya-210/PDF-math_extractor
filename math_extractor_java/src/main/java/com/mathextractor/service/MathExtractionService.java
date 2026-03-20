package com.mathextractor.service;

import com.mathextractor.model.MathExpression;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.regex.*;

/**
 * MathExtractionService
 * ──────────────────────
 * Core business logic for detecting and converting mathematical
 * expressions found in raw PDF text into LaTeX strings.
 *
 * Pipeline:
 *   1. Split raw text into candidate lines / tokens
 *   2. Filter with looksLikeMath() heuristic
 *   3. Match against MATH_PATTERNS → build LaTeX
 *   4. Deduplicate and return ordered list
 */
@Service
public class MathExtractionService {

    // ── Inner record to pair a compiled regex with its LaTeX builder ────────
    private record MathPattern(Pattern regex, Function<Matcher, String> builder) {}

    // ── 10 math patterns (compiled once at class-load time) ─────────────────
    private static final List<MathPattern> MATH_PATTERNS = List.of(

        // 1. Fractions  e.g.  3/4   (a+b)/(c-d)
        new MathPattern(
            Pattern.compile("([\\w]+|\\([\\w\\s+\\-*]+\\))\\s*/\\s*([\\w]+|\\([\\w\\s+\\-*]+\\))"),
            m -> "\\frac{" + m.group(1) + "}{" + m.group(2) + "}"
        ),

        // 2. Integrals  e.g.  ∫x dx   integral of f(x) dx
        new MathPattern(
            Pattern.compile("(?:∫|integral\\s+of)\\s*([\\w\\s+\\-*^]+?)(?:\\s+d[xyz])?(?=\\s|$|,)",
                Pattern.CASE_INSENSITIVE),
            m -> "\\int " + m.group(1).trim() + " \\, dx"
        ),

        // 3. Summations  e.g.  Σ i=1 to n   sum from i=0 to n
        new MathPattern(
            Pattern.compile("(?:Σ|sigma|sum)\\s*(?:from\\s+)?(\\w+\\s*=\\s*\\w+)\\s*(?:to\\s+)?(\\w+)",
                Pattern.CASE_INSENSITIVE),
            m -> "\\sum_{" + m.group(1) + "}^{" + m.group(2) + "}"
        ),

        // 4. Square roots  e.g.  √x   sqrt(x+1)
        new MathPattern(
            Pattern.compile("(?:√|sqrt)\\s*\\(?([\\w\\s+\\-*^/]+?)\\)?(?=\\s|$|[,;])",
                Pattern.CASE_INSENSITIVE),
            m -> "\\sqrt{" + m.group(1).trim() + "}"
        ),

        // 5. Exponents  e.g.  x^2   e^(x+1)
        new MathPattern(
            Pattern.compile("([\\w]+)\\^(\\d+|\\w+|\\([\\w\\s+\\-*]+\\))"),
            m -> m.group(1) + "^{" + m.group(2) + "}"
        ),

        // 6. Derivatives  e.g.  dy/dx   d/dx(sin x)
        new MathPattern(
            Pattern.compile("d([A-Za-z]?)/d([A-Za-z])\\s*\\(?([\\w\\s+\\-*^]+?)?\\)?"),
            m -> {
                String top = m.group(1).isEmpty() ? "d" : "d" + m.group(1);
                String bot = "d" + m.group(2);
                String expr = m.group(3) != null ? m.group(3).trim() : "";
                return expr.isEmpty()
                    ? "\\frac{" + top + "}{" + bot + "}"
                    : "\\frac{" + top + "}{" + bot + "}\\left(" + expr + "\\right)";
            }
        ),

        // 7. Limits  e.g.  lim x→∞   lim x->infinity
        new MathPattern(
            Pattern.compile("lim\\s+(\\w+)\\s*(?:→|->)\\s*(\\w+|∞|infinity)",
                Pattern.CASE_INSENSITIVE),
            m -> {
                String to = m.group(2).replace("infinity", "\\infty").replace("∞", "\\infty");
                return "\\lim_{" + m.group(1) + " \\to " + to + "}";
            }
        ),

        // 8. Greek letters spelled out  e.g.  alpha  beta  theta
        new MathPattern(
            Pattern.compile("\\b(alpha|beta|gamma|delta|epsilon|theta|lambda|mu|pi|sigma|omega)\\b",
                Pattern.CASE_INSENSITIVE),
            m -> "\\" + m.group(1).toLowerCase()
        ),

        // 9. Simple equations  e.g.  E = mc^2   F = ma
        new MathPattern(
            Pattern.compile("\\b([A-Za-z]\\w*)\\s*=\\s*([\\w+\\-*/^()\\s]+)"),
            m -> m.group(1) + " = " + m.group(2).trim()
        ),

        // 10. Matrices  e.g.  [a b; c d]
        new MathPattern(
            Pattern.compile("\\[([^\\]]+;[^\\]]+)\\]"),
            m -> {
                StringBuilder sb = new StringBuilder("\\begin{pmatrix}");
                String[] rows = m.group(1).split(";");
                for (int i = 0; i < rows.length; i++) {
                    sb.append(String.join(" & ", rows[i].trim().split("\\s+")));
                    if (i < rows.length - 1) sb.append(" \\\\ ");
                }
                sb.append("\\end{pmatrix}");
                return sb.toString();
            }
        )
    );

    // ── Math keywords used by the heuristic filter ────────────────────────
    private static final Set<String> MATH_KEYWORDS = Set.of(
        "integral","derivative","sum","product","limit","matrix",
        "equation","formula","function","lim","sqrt","log","sin",
        "cos","tan","exp","ln","mod","det","div","grad","curl"
    );

    // ── Math characters used by the heuristic filter ──────────────────────
    private static final String MATH_CHARS = "=<>+-*/^∫∑∏√∂∇∆±∞≤≥≠≈∈∉⊂⊃";

    // ── Compiled helper patterns ──────────────────────────────────────────
    private static final Pattern VARIABLE_EQ  = Pattern.compile("[A-Za-z]\\s*=\\s*[\\d\\w+\\-*]");
    private static final Pattern FRACTION_PAT = Pattern.compile("\\w+\\s*/\\s*\\w+");
    private static final Pattern EXPONENT_PAT = Pattern.compile("\\w+\\^[\\w(]");

    // ─────────────────────────────────────────────────────────────────────
    //  Public API
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Extract math expressions from a block of raw PDF text.
     *
     * @param fullText  concatenated text from all PDF pages
     * @return          ordered, deduplicated list of MathExpression objects
     */
    public List<MathExpression> extractMath(String fullText) {
        List<MathExpression> results   = new ArrayList<>();
        Set<String>          seenLatex = new LinkedHashSet<>();

        // Split on newlines and sentence boundaries
        String[] candidates = fullText.split("[\\n.;]");

        for (String raw : candidates) {
            raw = raw.strip();
            if (raw.length() < 3 || !looksLikeMath(raw)) continue;

            String latex = textToLatex(raw);
            if (latex != null && !seenLatex.contains(latex)) {
                seenLatex.add(latex);
                MathExpression expr = new MathExpression();
expr.setRaw(raw.length() > 200 ? raw.substring(0, 200) : raw);
expr.setLatex(latex);
expr.setDisplay("$$" + latex + "$$");
results.add(expr);
            }
        }

        return results;
    }

    // ─────────────────────────────────────────────────────────────────────
    //  Private helpers
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Heuristic filter – does this line look mathematical?
     * Scores on 5 signals; passes if score >= 1.
     */
    private boolean looksLikeMath(String text) {
        String lower = text.toLowerCase();

        // Signal 1: contains a recognised math character
        boolean hasMathChar = text.chars()
            .anyMatch(c -> MATH_CHARS.indexOf(c) >= 0);

        // Signal 2: contains a recognised math keyword
        boolean hasMathKeyword = MATH_KEYWORDS.stream()
            .anyMatch(lower::contains);

        // Signal 3: pattern like  X = something
        boolean hasVariableEq = VARIABLE_EQ.matcher(text).find();

        // Signal 4: fraction pattern  a/b
        boolean hasFraction = FRACTION_PAT.matcher(text).find();

        // Signal 5: exponent pattern  a^b
        boolean hasExponent = EXPONENT_PAT.matcher(text).find();

        int score = (hasMathChar ? 1 : 0)
                  + (hasMathKeyword ? 1 : 0)
                  + (hasVariableEq  ? 1 : 0)
                  + (hasFraction    ? 1 : 0)
                  + (hasExponent    ? 1 : 0);

        return score >= 1;
    }

    /**
     * Try every pattern in MATH_PATTERNS against the candidate string.
     * Return the first successful LaTeX conversion, or null if none match.
     */
    private String textToLatex(String raw) {
        for (MathPattern mp : MATH_PATTERNS) {
            Matcher m = mp.regex().matcher(raw);
            if (m.find()) {
                try {
                    return mp.builder().apply(m);
                } catch (Exception ignored) {
                    // builder failed (e.g. null group) – try next pattern
                }
            }
        }
        return null;
    }
}
