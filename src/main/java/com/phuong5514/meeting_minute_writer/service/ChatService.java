package com.phuong5514.meeting_minute_writer.service;

import java.util.Objects;

import org.springframework.stereotype.Service;

import com.phuong5514.meeting_minute_writer.dto.ChatRequest;
import com.phuong5514.meeting_minute_writer.dto.SummarizeFormat;
import com.phuong5514.meeting_minute_writer.dto.SummarizeRequest;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;

@Service
public class ChatService {
    private final Client client;

    public ChatService(Client client) {
        this.client = client;
    }

    public String chat(ChatRequest request) {
        GenerateContentResponse response =
            client.models.generateContent(
                "gemini-3-flash-preview",
                request.message(),
                null);
        return "Response to: " + request.message() + "\n" + response.text();
    }

    public String summarize(SummarizeRequest request) {
        String transcription = Objects.requireNonNullElse(request.transcription(), "").trim();
        if (transcription.isBlank()) {
            throw new IllegalArgumentException("transcription is empty");
        }

        SummarizeFormat format = Objects.requireNonNullElse(request.format(), SummarizeFormat.MEETING_MINUTES);
        String prompt = """
            Summarize the meeting transcript using this format:
            %s

            Transcript:
            %s
            """.formatted(format.instruction(), transcription);

        GenerateContentResponse response =
            client.models.generateContent(
                "gemini-3-flash-preview",
                prompt,
                null);
        return response.text();
    }
}
