package com.yewick.aibase.controller;

import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
public class ChatModelController {
    @Autowired
    private DeepSeekChatModel deepSeekChatModel;

    @GetMapping("/chat")
    public String generate(@RequestParam(value = "messsage",
            defaultValue = "who you are?") String message)
    {
        String result = deepSeekChatModel.call(message);
        System.out.println(result);
        return result;
    }

}
