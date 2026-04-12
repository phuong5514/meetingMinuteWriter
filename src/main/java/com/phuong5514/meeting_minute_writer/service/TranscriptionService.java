package com.phuong5514.meeting_minute_writer.service;

import org.springframework.stereotype.Service;

import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;

@Service
public class TranscriptionService {
    private final Client client;

    public TranscriptionService(Client client) {
        this.client = client;
    }

    public String transcribeAudio(byte[] audioData, String mimeType) {
        Content content = Content.fromParts(
            Part.fromText("Transcribe this audio. Return only the transcript."),
            Part.fromBytes(audioData, mimeType)
        );

        GenerateContentResponse response =
            client.models.generateContent("gemini-2.5-flash", content, null);

        return response.text();
    }
}
