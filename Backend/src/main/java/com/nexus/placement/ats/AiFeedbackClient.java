package com.nexus.placement.ats;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.placement.util.AppLogger;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

/**
 * Optional AI feedback layer. Disabled unless the deployer sets LLM_API_KEY (and optionally
 * LLM_BASE_URL / LLM_MODEL) as environment variables. No key is ever stored in code or config.
 * Works with any OpenAI-compatible chat-completions endpoint. If it is not configured or the call
 * fails, the caller simply keeps the offline ATS result.
 */
public final class AiFeedbackClient {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private AiFeedbackClient() {}

    public static boolean isConfigured() {
        String key = System.getenv("LLM_API_KEY");
        String base = System.getenv("LLM_BASE_URL");
        String model = System.getenv("LLM_MODEL");
        return key != null && !key.isBlank() && base != null && !base.isBlank() && model != null && !model.isBlank();
    }

    /** Returns short narrative feedback, or null when AI is not configured or unavailable. */
    public static String narrative(String resumeText, Map<String, Object> atsResult, String targetLabel) {
        if (!isConfigured()) return null;
        try {
            String base = System.getenv("LLM_BASE_URL").trim().replaceAll("/+$", "");
            String prompt = "You are an ATS resume reviewer for a college student. The rule-based ATS score is "
                    + atsResult.get("score") + "/100 for target role: " + (targetLabel == null ? "general" : targetLabel)
                    + ". Missing keywords: " + atsResult.get("missingKeywords")
                    + ". In under 150 words, give 4 specific, honest improvements. Never invent experience. Resume text:\n"
                    + resumeText.substring(0, Math.min(resumeText.length(), 6000));
            String body = MAPPER.writeValueAsString(Map.of(
                    "model", System.getenv("LLM_MODEL").trim(),
                    "temperature", 0.3,
                    "messages", java.util.List.of(Map.of("role", "user", "content", prompt))));
            HttpRequest req = HttpRequest.newBuilder(URI.create(base + "/chat/completions"))
                    .timeout(Duration.ofSeconds(30))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + System.getenv("LLM_API_KEY").trim())
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> res = HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() / 100 != 2) {
                AppLogger.warning("[AiFeedbackClient] AI provider returned HTTP " + res.statusCode());
                return null;
            }
            JsonNode node = MAPPER.readTree(res.body());
            return node.path("choices").path(0).path("message").path("content").asText(null);
        } catch (Exception e) {
            AppLogger.warning("[AiFeedbackClient] AI feedback unavailable: " + e.getMessage());
            return null;
        }
    }
}
