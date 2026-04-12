package com.phuong5514.meeting_minute_writer.dto;

public record ExportSummaryRequest(String summary, ExportSummaryFormat format) {
    public enum ExportSummaryFormat {
        PDF, MARKDOWN, HTML
    }
}

