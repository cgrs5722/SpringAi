package at.guigu.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/remotemcp")
@RequiredArgsConstructor
public class FetcherController {

    private final ChatClient chatClient;

    @GetMapping("/fetcher")
    public String fetcher(@RequestParam("question") String question) {
        return chatClient.prompt()
                .system("你是一个网页爬取专家，你可以运用工具爬取指定网页的内容并且进行总结")
                .user(question)
                .call()
                .content();

    }
}
