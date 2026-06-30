package com.yewick.aibase.controller;


import com.yewick.aibase.service.EmbeddingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/ai")
public class EmbeddingController {

    @Autowired
    private EmbeddingService embeddingService;

    @RequestMapping("/sim")
    public Map<String,String> findSimText
            (@RequestParam(value = "message") String message)
    {
        String str = embeddingService.findSim(message);
        return Map.of(message,str);
    }
}
