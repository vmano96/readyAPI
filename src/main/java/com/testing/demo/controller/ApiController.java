package com.testing.demo.controller;

import com.testing.demo.service.AiConversionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/rest")
public class ApiController {

    @Autowired
    AiConversionService aiConversionService;

    @PostMapping("/ai-convert")
    public String convertUsingAI(@RequestBody String xml) {
        return aiConversionService.convertXmlToJson(xml);
    }

}
