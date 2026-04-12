package com.phuong5514.meeting_minute_writer.dto;

import java.util.Arrays;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum SummarizeFormat {
    MEETING_MINUTES(
        "meeting_minutes",
        "Produce structured meeting minutes with topic, key discussion points, decisions, and next steps."),
    ACTION_ITEMS(
        "action_items",
        "Extract only action items with owner, deadline (if present), and status assumptions."),
    EXECUTIVE_BRIEF(
        "executive_brief",
        "Provide concise executive brief with business impact, risks, and decisions."),
    BULLET_POINTS(
        "bullet_points",
        "Summarize into short, scannable bullet points only."),
    TIMELINE(
        "timeline",
        "Summarize in chronological timeline of what happened and what follows.");

    private final String value;
    private final String instruction;

    SummarizeFormat(String value, String instruction) {
        this.value = value;
        this.instruction = instruction;
    }

    @JsonValue
    public String value() {
        return value;
    }

    public String instruction() {
        return instruction;
    }

    @JsonCreator
    public static SummarizeFormat fromValue(String value) {
        if (value == null || value.isBlank()) {
            return MEETING_MINUTES;
        }

        return Arrays.stream(values())
            .filter(format -> format.value.equalsIgnoreCase(value.trim()))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Unsupported summarize format: " + value));
    }
}