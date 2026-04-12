package com.phuong5514.meeting_minute_writer.service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

@Service
public class HtmlExportService {
    private static final DateTimeFormatter FILE_TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private final MarkdownService markdownService;

    public HtmlExportService(MarkdownService markdownService) {
        this.markdownService = markdownService;
    }

    public ExportFilePayload exportToHtmlFile(String summary) {
        String normalizedSummary = summary == null ? "" : summary.trim();
        if (normalizedSummary.isBlank()) {
            throw new IllegalArgumentException("summary is empty");
        }

        String fileName = "meeting-summary-" + LocalDateTime.now().format(FILE_TS) + ".html";

        String content = "# Meeting Summary\n\n" + normalizedSummary;
        String bodyHtml = markdownService.markdownToHtml(content);
        String html = """
            <!doctype html>
            <html lang=\"en\">
            <head>
              <meta charset=\"UTF-8\">
              <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">
              <title>Meeting Summary</title>
              <style>
                body { font-family: Segoe UI, Arial, sans-serif; margin: 2rem auto; max-width: 900px; line-height: 1.6; color: #1c1c1c; }
                h1, h2, h3 { color: #123b55; }
                pre, code { background: #f3f4f6; border-radius: 6px; }
              </style>
            </head>
            <body>
            %s
            </body>
            </html>
            """.formatted(bodyHtml);

        return new ExportFilePayload(
            fileName,
            "text/html; charset=UTF-8",
            html.getBytes(StandardCharsets.UTF_8));
    }
}