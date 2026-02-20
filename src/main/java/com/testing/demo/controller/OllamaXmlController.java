package com.testing.demo.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;
import org.xml.sax.InputSource;

import java.io.StringReader;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/apiV2")
public class OllamaXmlController {

    private static final String OLLAMA_URL =
            "http://localhost:11434/api/generate";

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostMapping(value = "/convert", consumes = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<?> convert(@RequestBody String xmlInput) {
        try {

            System.out.println("Inside Convert Endpoint...");

            String soapXml = extractSoapEnvelope(xmlInput);

            String prompt = """
            Convert the following SOAP XML into JSON.

            Rules:
            - REMOVE Envelope.
            - REMOVE Header.
            - REMOVE Body.
            - REMOVE ALL namespace prefixes.
            - Return ONLY business payload.
            - STRICT valid JSON only.
            - No explanation.
            - No markdown.

            XML:
            """ + soapXml;

            Map<String, Object> request = new HashMap<>();
            request.put("model", "mistral");
            request.put("prompt", prompt);
            request.put("stream", false);
            request.put("temperature", 0);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity =
                    new HttpEntity<>(request, headers);

            System.out.println("calling Ollama...");
            ResponseEntity<Map> response =
                    restTemplate.postForEntity(
                            OLLAMA_URL,
                            entity,
                            Map.class
                    );

            String raw = response.getBody().get("response").toString();
            System.out.println("raw : " + raw);
            String cleaned = cleanJson(raw);
            System.out.println("cleaned : " + cleaned);

            return ResponseEntity.ok(cleaned);
            /*JsonNode jsonNode = objectMapper.readTree(cleaned);

            String pretty = objectMapper
                    .writerWithDefaultPrettyPrinter()
                    .writeValueAsString(jsonNode);

            return ResponseEntity.ok(pretty);*/

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error: " + e.getMessage());
        }
    }

    private String extractSoapEnvelope(String xml) throws Exception {

        if (!xml.contains("<soapenv:Envelope") &&
                !xml.contains("<soap:Envelope")) {
            return xml; // Already plain SOAP
        }

        Document doc = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder()
                .parse(new InputSource(new StringReader(xml)));

        NodeList list = doc.getElementsByTagName("*");

        for (int i = 0; i < list.getLength(); i++) {
            Node node = list.item(i);
            if (node.getNodeName().contains("Envelope")) {
                return nodeToString(node);
            }
        }

        return xml;
    }

    private String nodeToString(Node node) throws Exception {
        return node.getTextContent();
    }

    private String cleanJson(String response) {
        response = response.trim();

        if (response.startsWith("```")) {
            response = response.replaceAll("```json", "");
            response = response.replaceAll("```", "");
        }

        return response.trim();
    }
}
