package com.phuong5514.meeting_minute_writer.service;

public record ExportFilePayload(String fileName, String contentType, byte[] content) {
}