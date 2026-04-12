package com.phuong5514.meeting_minute_writer.dto;

// transcription, with Json format
public record SummarizeRequest(String transcription, SummarizeFormat format) {}
