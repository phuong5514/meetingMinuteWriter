package com.phuong5514.meeting_minute_writer.controller;

import java.io.IOException;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.phuong5514.meeting_minute_writer.dto.ChatRequest;
import com.phuong5514.meeting_minute_writer.dto.ExportSummaryRequest;
import com.phuong5514.meeting_minute_writer.dto.ExportSummaryRequest.ExportSummaryFormat;
import com.phuong5514.meeting_minute_writer.dto.SummarizeRequest;
import com.phuong5514.meeting_minute_writer.service.ChatService;
import com.phuong5514.meeting_minute_writer.service.ExportFilePayload;
import com.phuong5514.meeting_minute_writer.service.HtmlExportService;
import com.phuong5514.meeting_minute_writer.service.PdfExportService;
import com.phuong5514.meeting_minute_writer.service.SummaryExportService;
import com.phuong5514.meeting_minute_writer.service.TranscriptionService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;



@RestController
public class Controller {

    private final ChatService chatService;
    private final TranscriptionService transcriptionService;
    private final SummaryExportService summaryExportService;
    private final HtmlExportService htmlExportService;
    private final PdfExportService pdfExportService;

    public Controller(
            ChatService chatService,
            TranscriptionService transcriptionService,
            SummaryExportService summaryExportService,
            HtmlExportService htmlExportService,
            PdfExportService pdfExportService) {
        this.chatService = chatService;
        this.transcriptionService = transcriptionService;
        this.summaryExportService = summaryExportService;
        this.htmlExportService = htmlExportService;
        this.pdfExportService = pdfExportService;
    }

    @PostMapping("/chat")
    public String chat(@RequestBody ChatRequest request) {
        return chatService.chat(request);
    }

    @PostMapping("/transcribe")
    public String transcribe(@RequestParam("audioData") MultipartFile audioData) throws IOException {
        if (audioData.isEmpty()) {
            throw new IllegalArgumentException("audioData is empty");
        }

        String mimeType = audioData.getContentType();
        if (mimeType == null || mimeType.isBlank()) {
            mimeType = "audio/wav";
        }

        return transcriptionService.transcribeAudio(audioData.getBytes(), mimeType);
    }

    @PostMapping("/summarize")
    public String summarize(@RequestBody SummarizeRequest request) {
        return chatService.summarize(request);
    }

    @PostMapping("/export-summary")
    public ResponseEntity<ByteArrayResource> exportSummary(@RequestBody ExportSummaryRequest request) throws IOException {
        final ExportSummaryFormat format = request.format();
        ExportFilePayload payload = switch (format) {
            case MARKDOWN -> summaryExportService.exportToMarkdownFile(request.summary());
            case HTML -> htmlExportService.exportToHtmlFile(request.summary());
            case PDF -> pdfExportService.exportToPdfFile(request.summary());
        };

        MediaType mediaType = MediaType.parseMediaType(payload.contentType());
        ByteArrayResource resource = new ByteArrayResource(payload.content());
        return ResponseEntity.ok()
            .contentType(mediaType)
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + payload.fileName() + "\"")
            .contentLength(payload.content().length)
            .body(resource);
    }
}
