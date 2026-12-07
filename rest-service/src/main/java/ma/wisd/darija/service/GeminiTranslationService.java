package ma.wisd.darija.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import ma.wisd.darija.config.AppSettings;

import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

@ApplicationScoped
public class GeminiTranslationService {

    private static final List<String> MODELS = List.of(
            "gemini-flash-lite-latest",
            "gemini-3.5-flash-lite",
            "gemini-3.1-flash-lite",
            "gemini-3.6-flash",
            "gemini-flash-latest"
    );

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    public String translate(String sourceText) throws IOException, InterruptedException {
        String apiKey = AppSettings.get("GEMINI_API_KEY");
        if (apiKey.isBlank()) {
            throw new IllegalStateException(
                    "Gemini API key is missing. Put GEMINI_API_KEY in the project .env file.");
        }

        JsonObject payload = Json.createObjectBuilder()
                .add("contents", Json.createArrayBuilder()
                        .add(Json.createObjectBuilder()
                                .add("parts", Json.createArrayBuilder()
                                        .add(Json.createObjectBuilder()
                                                .add("text", prompt(sourceText))))))
                .add("generationConfig", Json.createObjectBuilder()
                        .add("temperature", 0.2)
                        .add("maxOutputTokens", 256))
                .build();

        IOException lastError = null;
        for (String model : MODELS) {
            for (int attempt = 1; attempt <= 2; attempt++) {
                try {
                    HttpResponse<String> response = call(model, apiKey, payload.toString());
                    int status = response.statusCode();
                    if (status == 200) {
                        return extractText(response.body());
                    }
                    if (status == 429 || status == 503) {
                        lastError = new IOException("Gemini is busy (" + status + ")");
                        Thread.sleep(400L * attempt);
                        continue;
                    }
                    if (status == 404) {
                        break;
                    }
                    lastError = new IOException("Gemini HTTP " + status);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw e;
                } catch (IOException e) {
                    lastError = e;
                }
            }
        }
        throw lastError != null
                ? lastError
                : new IOException("Gemini is currently unavailable. Try again in a few seconds.");
    }

    private HttpResponse<String> call(String model, String apiKey, String body)
            throws IOException, InterruptedException {
        String url = "https://generativelanguage.googleapis.com/v1beta/models/"
                + model + ":generateContent?key=" + apiKey;
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static String prompt(String sourceText) {
        return """
                Translate the following text into authentic Moroccan Darija (Moroccan Arabic dialect).
                Output ONLY the translation. No quotes, no transliteration notes, no explanations.
                If the source is already Darija, keep the meaning and write it naturally in Darija.

                Text:
                """ + sourceText;
    }

    private static String extractText(String body) {
        try (JsonReader reader = Json.createReader(new StringReader(body))) {
            JsonObject root = reader.readObject();
            JsonArray candidates = root.getJsonArray("candidates");
            if (candidates == null || candidates.isEmpty()) {
                throw new IllegalStateException("Gemini returned no candidates");
            }
            JsonObject content = candidates.getJsonObject(0).getJsonObject("content");
            JsonArray parts = content.getJsonArray("parts");
            if (parts == null || parts.isEmpty()) {
                throw new IllegalStateException("Gemini returned no parts");
            }
            return parts.getJsonObject(0).getString("text").trim();
        }
    }
}
