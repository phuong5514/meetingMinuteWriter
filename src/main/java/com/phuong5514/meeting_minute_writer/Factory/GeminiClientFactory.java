package com.phuong5514.meeting_minute_writer.Factory;

import java.util.stream.Stream;

import com.google.genai.Client;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GeminiClientFactory {
    @Bean
    public Client geminiClient() {
        return createClient();
    }

    public static Client createClient() {
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .ignoreIfMalformed()
                .load();

        String apiKey = Stream.of(
                dotenv.get("GOOGLE_API_KEY"),
                dotenv.get("GEMINI_API_KEY"),
                System.getenv("GOOGLE_API_KEY"),
                System.getenv("GEMINI_API_KEY"))
                .filter(value -> value != null && !value.isBlank())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Missing API key. Set GOOGLE_API_KEY or GEMINI_API_KEY in .env or environment variables."));

        return Client.builder().apiKey(apiKey).build();
    }
}
