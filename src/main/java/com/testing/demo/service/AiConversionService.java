package com.testing.demo.service;

import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.stereotype.Service;

@Service
public class AiConversionService {

    private final OpenAiChatModel chatModel;

    public AiConversionService(OpenAiChatModel chatModel) {
        this.chatModel = chatModel;
    }

    public String convertXmlToJson(String xml) {

        String prompt = """
        Convert the following ReadyAPI SOAP XML into clean JSON.
        Remove namespaces and SOAP envelope.
        Return only valid JSON.
        
        XML:
        """ + xml;

        return chatModel.call(prompt);
    }
}