package com.testing.demo.controller;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@RestController
@RequestMapping("/api")
public class ClaudeXmlController {

    private static final String CLAUDE_URL =
            "https://api.anthropic.com/v1/messages";

    private static final String CLAUDE_API_KEY = "";

    private final RestTemplate restTemplate = new RestTemplate();

    @PostMapping(value = "/convert", consumes = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<?> convert(@RequestBody String xmlInput) {

        try {

            HttpHeaders headers = new HttpHeaders();
            headers.set("x-api-key", CLAUDE_API_KEY);
            headers.set("anthropic-version", "2023-06-01");
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> body = new HashMap<>();
            body.put("model", "claude-3-haiku-20240307");
            body.put("max_tokens", 1000);

            Map<String, String> messageContent = new HashMap<>();
            messageContent.put("role", "user");
            messageContent.put("content",
                    "Convert the following ReadyAPI SOAP XML into clean JSON for Hoppscotch regression testing." +
                            "Return ONLY valid JSON without explanation.\n\n" + xmlInput
            );

            body.put("messages", List.of(messageContent));

            HttpEntity<Map<String, Object>> request =
                    new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    CLAUDE_URL,
                    HttpMethod.POST,
                    request,
                    String.class
            );

            return ResponseEntity.ok(response.getBody());

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Claude Error: " + e.getMessage());
        }
    }
}
