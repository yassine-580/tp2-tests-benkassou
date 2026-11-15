package ma.emsi.benkassou.tp2.tests;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;

import java.time.Duration;

final class Gemini {
    private Gemini() {
    }

    static ChatModel chat() {
        return chat("gemini-3.5-flash", false);
    }

    static ChatModel chat(String defaultModel, boolean log) {
        return GoogleGenAiChatModel.builder()
                .apiKey(apiKey())
                .modelName(System.getenv().getOrDefault("GEMINI_MODEL", defaultModel))
                .temperature(0.7)
                .timeout(Duration.ofSeconds(60))
                .logRequestsAndResponses(log)
                .build();
    }

    static String apiKey() {
        String key = System.getenv("GEMINI_API_KEY");
        if (key == null || key.isBlank()) {
            key = System.getenv("GOOGLE_API_KEY");
        }
        if (key == null || key.isBlank()) {
            throw new IllegalStateException("Définissez GEMINI_API_KEY avant de lancer le test.");
        }
        return key;
    }
}
