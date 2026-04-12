package com.phuong5514.meeting_minute_writer.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;

@Service
public class PdfExportService {
    private static final DateTimeFormatter FILE_TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final List<String> FALLBACK_FONT_PATHS = Arrays.asList(
        "C:/Windows/Fonts/arial.ttf",
        "C:/Windows/Fonts/segoeui.ttf",
        "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
        "/Library/Fonts/Arial Unicode.ttf",
        "/Library/Fonts/Arial.ttf");
    private static final List<String> FALLBACK_BOLD_FONT_PATHS = Arrays.asList(
        "C:/Windows/Fonts/arialbd.ttf",
        "C:/Windows/Fonts/segoeuib.ttf",
        "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",
        "/Library/Fonts/Arial Bold.ttf");

    public ExportFilePayload exportToPdfFile(String summary) throws IOException {
        String normalizedSummary = summary == null ? "" : summary.trim();
        if (normalizedSummary.isBlank()) {
            throw new IllegalArgumentException("summary is empty");
        }

        String fileName = "meeting-summary-" + LocalDateTime.now().format(FILE_TS) + ".pdf";
        byte[] pdfBytes;

        try (PDDocument document = new PDDocument()) {
            float margin = 50;
            float fontSize = 12;
            float headingSize = 17;
            float leading = 1.55f * fontSize;

            PDFont bodyFont = loadFont(document, "/fonts/NotoSans-Regular.ttf", FALLBACK_FONT_PATHS, PDType1Font.HELVETICA);
            PDFont boldFont = loadFont(document, "/fonts/NotoSans-Bold.ttf", FALLBACK_BOLD_FONT_PATHS, PDType1Font.HELVETICA_BOLD);

            String printableSummary = normalizedSummary;
            if (bodyFont instanceof PDType1Font) {
                // Type1 fallback cannot encode many Unicode chars; keep export alive.
                printableSummary = normalizedSummary.replaceAll("[^\\x20-\\x7E\\r\\n\\t]", "?");
            }

            PDPage page = new PDPage(PDRectangle.LETTER);
            document.addPage(page);

            float width = page.getMediaBox().getWidth() - (2 * margin);
            float y = page.getMediaBox().getHeight() - margin;

            try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
                stream.setFont(boldFont, headingSize);
                stream.beginText();
                stream.newLineAtOffset(margin, y);
                stream.showText("Meeting Summary");
                stream.endText();
            }

            y -= (leading * 2);

            String[] rawLines = printableSummary.split("\\R", -1);
            for (String rawLine : rawLines) {
                StyledLine styledLine = styleLine(rawLine, fontSize);
                PDFont lineFont = styledLine.bold ? boldFont : bodyFont;

                List<String> wrapped = wrapText(styledLine.text, width - styledLine.indent, styledLine.size, lineFont);
                if (wrapped.isEmpty()) {
                    wrapped = List.of("");
                }

                for (String piece : wrapped) {
                    if (y < margin) {
                        page = new PDPage(PDRectangle.LETTER);
                        document.addPage(page);
                        y = page.getMediaBox().getHeight() - margin;
                    }

                    try (PDPageContentStream lineStream = new PDPageContentStream(
                            document,
                            page,
                            PDPageContentStream.AppendMode.APPEND,
                            true,
                            true)) {
                        lineStream.setFont(lineFont, styledLine.size);
                        lineStream.beginText();
                        lineStream.newLineAtOffset(margin + styledLine.indent, y);
                        lineStream.showText(piece);
                        lineStream.endText();
                    }

                    y -= Math.max(leading, styledLine.size * 1.5f);
                }

                y -= 2;
            }

            try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                document.save(output);
                pdfBytes = output.toByteArray();
            }
        }

        return new ExportFilePayload(fileName, "application/pdf", pdfBytes);
    }

    private PDFont loadFont(PDDocument document, String classpathFont, List<String> fallbackPaths, PDFont defaultFont) throws IOException {
        try (InputStream fontStream = getClass().getResourceAsStream(classpathFont)) {
            if (fontStream != null) {
                return PDType0Font.load(document, fontStream);
            }
        }

        for (String fontPath : fallbackPaths) {
            Path path = Paths.get(fontPath);
            if (java.nio.file.Files.exists(path)) {
                return PDType0Font.load(document, path.toFile());
            }
        }

        return defaultFont;
    }

    private StyledLine styleLine(String rawLine, float baseFontSize) {
        String trimmed = rawLine == null ? "" : rawLine.stripTrailing();
        if (trimmed.startsWith("### ")) {
            return new StyledLine(trimmed.substring(4), baseFontSize + 1, true, 0);
        }
        if (trimmed.startsWith("## ")) {
            return new StyledLine(trimmed.substring(3), baseFontSize + 2, true, 0);
        }
        if (trimmed.startsWith("# ")) {
            return new StyledLine(trimmed.substring(2), baseFontSize + 4, true, 0);
        }
        if (trimmed.startsWith("- ") || trimmed.startsWith("* ")) {
            return new StyledLine("• " + trimmed.substring(2), baseFontSize, false, 12);
        }

        return new StyledLine(trimmed, baseFontSize, false, 0);
    }

    private List<String> wrapText(String text, float width, float fontSize, PDFont font) throws IOException {
        List<String> lines = new ArrayList<>();
        String[] paragraphs = text.split("\\R", -1);

        for (String paragraph : paragraphs) {
            if (paragraph.isBlank()) {
                lines.add("");
                continue;
            }

            StringBuilder line = new StringBuilder();
            String[] words = paragraph.split("\\s+");
            for (String word : words) {
                String candidate = line.isEmpty() ? word : line + " " + word;
                float candidateWidth = (font.getStringWidth(candidate) / 1000f) * fontSize;

                if (candidateWidth > width && !line.isEmpty()) {
                    lines.add(line.toString());
                    line = new StringBuilder(word);
                } else {
                    line = new StringBuilder(candidate);
                }
            }

            if (!line.isEmpty()) {
                lines.add(line.toString());
            }
        }

        return lines;
    }

    private record StyledLine(String text, float size, boolean bold, float indent) {
    }
}