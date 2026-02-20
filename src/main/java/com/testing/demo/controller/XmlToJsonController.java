package com.testing.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/apiold")
public class XmlToJsonController {

    @Autowired
    private RestTemplate restTemplate;

    private static final String HF_URL =  "https://huggingface.co/meta-llama/Llama-3.1-8B-Instruct";

    private static final String HF_TOKEN = "";

    @PostMapping(value = "/convert", consumes = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<?> convert(@RequestBody String xmlInput) {

        try {
            System.out.println("hi from controller..");
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(HF_TOKEN);
            headers.setContentType(MediaType.APPLICATION_JSON);

            String prompt = """
                    Convert this XML to JSON. 
                    Only return valid JSON. 
                    
                    XML:
                    %s
                    """.formatted(xmlInput);

            Map<String, Object> body = new HashMap<>();
            body.put("inputs", prompt);

            HttpEntity<Map<String, Object>> request =
                    new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    HF_URL,
                    HttpMethod.POST,
                    request,
                    String.class
            );

            return ResponseEntity.ok(response.getBody());

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("AI Error: " + e.getMessage());
        }
    }
}
