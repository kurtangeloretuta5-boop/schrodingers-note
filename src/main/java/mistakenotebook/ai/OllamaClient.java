package mistakenotebook.ai;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Consumer;
import java.util.stream.Stream;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/** Sends chat requests only to an Ollama server on this computer. */
public final class OllamaClient {
    public static final String DEFAULT_MODEL = "llama3.2:3b";
    private static final URI CHAT_ENDPOINT = URI.create("http://127.0.0.1:11434/api/chat");

    private final HttpClient httpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(3))
        .build();
    private final ObjectMapper json = new ObjectMapper();

    public record Message(String role, String content) {}

    public CompletableFuture<String> chat(
        String model,
        String systemPrompt,
        List<Message> messages,
        Consumer<String> onToken
    ) {
        if (model == null || model.isBlank()) {
            return CompletableFuture.failedFuture(
                new IllegalArgumentException("An Ollama model name is required."));
        }
        ObjectNode requestBody = json.createObjectNode();
        requestBody.put("model", model);
        requestBody.put("stream", true);
        ObjectNode options = requestBody.putObject("options");
        options.put("num_predict", 256);
        ArrayNode requestMessages = requestBody.putArray("messages");
        addMessage(requestMessages, "system", systemPrompt);
        for (Message message : messages) {
            addMessage(requestMessages, message.role(), message.content());
        }

        final String requestJson;
        try {
            requestJson = json.writeValueAsString(requestBody);
        } catch (IOException error) {
            return CompletableFuture.failedFuture(error);
        }

        HttpRequest request = HttpRequest.newBuilder(CHAT_ENDPOINT)
            .timeout(Duration.ofMinutes(5))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(requestJson))
            .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofLines())
            .thenApplyAsync(response -> readReply(response, onToken));
    }

    private void addMessage(ArrayNode messages, String role, String content) {
        ObjectNode message = messages.addObject();
        message.put("role", role);
        message.put("content", content);
    }

    private String readReply(HttpResponse<Stream<String>> response, Consumer<String> onToken) {
        StringBuilder reply = new StringBuilder();
        try (Stream<String> lines = response.body()) {
            Iterator<String> iterator = lines.iterator();
            while (iterator.hasNext()) {
                String line = iterator.next();
                JsonNode body = json.readTree(line);
                if (body == null || !body.isObject()) {
                    throw new IOException("Ollama returned an invalid response.");
                }
                if (response.statusCode() < 200 || response.statusCode() >= 300) {
                    throw new IOException(body.path("error").asText("HTTP " + response.statusCode()));
                }
                if (body.has("error")) {
                    throw new IOException(body.path("error").asText());
                }
                String token = body.path("message").path("content").asText();
                if (!token.isEmpty()) {
                    reply.append(token);
                    onToken.accept(token);
                }
            }
        } catch (IOException error) {
            throw new CompletionException(new IOException(
                "Ollama returned an unreadable response: " + error.getMessage(), error));
        }

        if (reply.isEmpty()) {
            throw new CompletionException(new IOException(
                "Ollama returned an empty reply. Check that the selected model supports chat."));
        }
        return reply.toString();
    }
}
