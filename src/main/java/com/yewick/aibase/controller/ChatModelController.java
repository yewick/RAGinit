package com.yewick.aibase.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.deepseek.DeepSeekAssistantMessage;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.deepseek.DeepSeekChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/ai")
public class ChatModelController {
    @Autowired
    private DeepSeekChatModel chatModel;

    @GetMapping("/chat")
    public String generate(@RequestParam(value = "message",
            defaultValue = "who you are?") String message)
    {
        String result = chatModel.call(message);
        System.out.println(result);
        return result;
    }

    @GetMapping("/chat1")
    public Flux<ChatResponse> generate1(@RequestParam(value = "message",
            defaultValue = "who you are?") String message) {
        System.out.println("message = " + message);
        Prompt prompt = new Prompt(new UserMessage(message));
        Flux<ChatResponse> stream = chatModel.stream(prompt);
        return stream;
    }

    @GetMapping("/chat2")
    public Flux<String> generate2(@RequestParam(value = "message",
            defaultValue = "who you are?") String message,
                                  HttpServletResponse response)
    {
        response.setCharacterEncoding(StandardCharsets.UTF_8);
        System.out.println("message = " + message);
        Prompt prompt = new Prompt(new UserMessage(message));
        Flux<ChatResponse> stream = chatModel.stream(prompt);
        Flux<String> map = stream
                .map(chatResponse -> {
                    try {
                        var output = chatResponse.getResult().getOutput();
                        // 优先取最终回答的 text
                        String text = output.getText();
                        if (StringUtils.hasText(text)) {
                            return text;
                        }
                        // text 为 null 时，取 DeepSeek 推理过程的内容
                        if (output instanceof DeepSeekAssistantMessage deepMsg) {
                            String reasoning = deepMsg.getReasoningContent();
                            return reasoning != null ? reasoning : "";
                        }
                        return "";
                    } catch (NullPointerException e) {
                        return "";
                    }
                })
                .filter(StringUtils::hasText);

        System.out.println("map = " + map);
        return map;
    }

    @GetMapping("/runOption")
    public String runTimeOptions(@RequestParam(value = "message" ,defaultValue = "one sentence introduce your llm")
                                 String message,
                                 @RequestParam(value = "temp", required = false)
                                 Double temp)
    {
        System.out.println("message = " + message);
        Prompt prompt;
        if(temp == null)
        {
            prompt = new Prompt(message);
            System.out.println("use default temp ...");
        }
        else
        {
            DeepSeekChatOptions builder = DeepSeekChatOptions.builder()
                    .temperature(temp)
                    .build();
            System.out.println("right now temp = " + temp);
            prompt = new Prompt(message,builder);
        }

        ChatResponse response = chatModel.call(prompt);
        return response.getResult().getOutput().getText();
    }
}
