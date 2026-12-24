
package codeSenseAI.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class CodeReviewService {

    @Value("${groq.api.key}")
    private String apiKey;

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public CodeReviewService(ObjectMapper objectMapper) {
        this.restClient = RestClient.create();
        this.objectMapper = objectMapper;
    }

    public String reviewCode(String code) {

        try {
            String prompt = """
                    Review the following Java code.

                    1. Identify bugs and errors.
                    2. Explain the code in simple English.
                    3. Analyze time complexity.
                    4. Analyze space complexity.
                    5. Suggest improvements.
                    6. Mention important edge cases.

                    Code:
                    """ + code;

            Map<String, Object> request = Map.of(
                "model", "openai/gpt-oss-120b",
                "messages", List.of(
                    Map.of(
                        "role", "system",
                        "content", "You are an expert Java code reviewer."
                    ),
                    Map.of(
                        "role", "user",
                        "content", prompt
                    )
                )
            );

            String response = restClient.post()
                .uri("https://api.groq.com/openai/v1/chat/completions")
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .body(request)
                .retrieve()
                .body(String.class);

            JsonNode json = objectMapper.readTree(response);

            return json.get("choices")
                       .get(0)
                       .get("message")
                       .get("content")
                       .asText();

        } catch (Exception e) {
            return "AI Review Error: " + e.getMessage();
        }
    }
}
