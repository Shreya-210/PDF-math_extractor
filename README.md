# 🔢 MathExtract — PDF Math Expression Extractor

![Java](https://img.shields.io/badge/Java-22-orange?style=for-the-badge&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2.3-green?style=for-the-badge&logo=springboot)
![Apache PDFBox](https://img.shields.io/badge/Apache_PDFBox-3.0.2-red?style=for-the-badge)
![MathJax](https://img.shields.io/badge/MathJax-3.0-blue?style=for-the-badge)
![License](https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge)

> A full-stack web application that uploads a PDF and automatically extracts mathematical expressions, rendering them beautifully as LaTeX using MathJax 3.


## ✨ Features

- 📤 **Drag & Drop PDF Upload** — intuitive file upload with drag-and-drop support
- 🔍 **Smart Math Detection** — heuristic filter with 5 scoring signals
- 🧮 **10 Expression Types** — fractions, integrals, summations, roots, derivatives, limits, matrices, Greek letters, exponents, equations
- 📐 **LaTeX Rendering** — MathJax 3 renders all expressions beautifully in browser
- 📋 **Copy LaTeX** — one-click copy of any LaTeX expression to clipboard
- 📊 **Stats Panel** — shows pages processed, expressions found, characters extracted
- 🌙 **Dark UI** — modern dark-themed responsive interface
- 📱 **Responsive** — works on desktop, tablet, and mobile

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 22, Spring Boot 3.2.3 |
| PDF Processing | Apache PDFBox 3.0.2 |
| Frontend | HTML5, CSS3, Vanilla JavaScript |
| Math Rendering | MathJax 3 |
| Build Tool | Maven 3.9+ |
| Server | Embedded Tomcat (Spring Boot) |

---

## 📁 Project Structure

```
math_extractor_java/
├── pom.xml                                           ← Maven build file
├── README.md
└── src/
    └── main/
        ├── java/com/mathextractor/
        │   ├── MathExtractApplication.java           ← Entry point
        │   ├── controller/
        │   │   ├── MathExtractController.java        ← REST API
        │   │   └── WebController.java                ← Serves frontend
        │   ├── service/
        │   │   ├── PdfService.java                   ← PDFBox extraction
        │   │   └── MathExtractionService.java        ← Math detection + LaTeX
        │   └── model/
        │       ├── MathExpression.java               ← DTO: one expression
        │       └── ExtractionResult.java             ← DTO: API response
        └── resources/
            ├── application.properties                ← Config
            └── templates/
                └── index.html                        ← Frontend UI
```

---

## ⚙️ Prerequisites

Make sure these are installed before running:

| Tool | Version | Download |
|------|---------|----------|
| Java JDK | 17 or 22 | https://adoptium.net |
| Maven | 3.8+ | https://maven.apache.org/download.cgi |
| VS Code | Latest | https://code.visualstudio.com |

### VS Code Extensions Required
- **Extension Pack for Java** — by Microsoft
- **Spring Boot Extension Pack** — by VMware (optional)

---

## 🚀 Getting Started

### 1. Clone the Repository
```bash
git clone https://github.com/Shreya-210/math-extractor.git
cd math-extractor
```

### 2. Verify Java and Maven
```bash
java -version
mvn -version
```

### 3. Run the Application
```bash
mvn spring-boot:run
```

### 4. Open in Browser
```
http://localhost:8080
```

---

## 📖 How to Use

1. Open **http://localhost:8080** in your browser
2. **Drag and drop** a PDF file or click to browse
3. Click **"Extract Math Expressions"**
4. View all extracted equations rendered as LaTeX
5. Click **"copy"** on any card to copy the LaTeX code

---

## 🧮 Supported Math Expression Types

| Type | Input Example | LaTeX Output |
|------|--------------|--------------|
| Fraction | `a/b` | `\frac{a}{b}` |
| Integral | `∫x dx` | `\int x \, dx` |
| Summation | `Σ i=1 to n` | `\sum_{i=1}^{n}` |
| Square Root | `sqrt(x+1)` | `\sqrt{x+1}` |
| Exponent | `x^2` | `x^{2}` |
| Derivative | `dy/dx` | `\frac{dy}{dx}` |
| Limit | `lim x→∞` | `\lim_{x \to \infty}` |
| Greek Letter | `alpha` | `\alpha` |
| Equation | `E = mc^2` | `E = mc^2` |
| Matrix | `[a b; c d]` | `\begin{pmatrix}...\end{pmatrix}` |

---

## ⚠️ Known Limitations

- Works best with **text-layer PDFs** (not scanned/image PDFs)
- For scanned PDFs, integrate **Tesseract OCR** via `tess4j`
- For higher accuracy on academic papers, consider **MathPix API**
- Math detection is regex/heuristic based — complex nested expressions may not parse perfectly

---

## 📄 License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.

