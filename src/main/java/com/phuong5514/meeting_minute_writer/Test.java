package com.phuong5514.meeting_minute_writer;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import com.phuong5514.meeting_minute_writer.Factory.GeminiClientFactory;

public class Test {
  public static void main(String[] args) {

    Client client = GeminiClientFactory.createClient();

    GenerateContentResponse response =
        client.models.generateContent("gemini-3-flash-preview", "How does AI work?", null);

    System.out.println(response.text());
  }
}