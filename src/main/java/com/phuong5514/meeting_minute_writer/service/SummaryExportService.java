package com.phuong5514.meeting_minute_writer.service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

@Service
public class SummaryExportService {
    private static final DateTimeFormatter FILE_TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    public ExportFilePayload exportToMarkdownFile(String summary) {
        String normalizedSummary = summary == null ? "" : summary.trim();
        if (normalizedSummary.isBlank()) {
            throw new IllegalArgumentException("summary is empty");
        }

        String fileName = "meeting-summary-" + LocalDateTime.now().format(FILE_TS) + ".md";
        String markdownBody = "# Meeting Summary\n\n" + normalizedSummary + "\n";
        return new ExportFilePayload(
            fileName,
            "text/markdown; charset=UTF-8",
            markdownBody.getBytes(StandardCharsets.UTF_8));
    }
}