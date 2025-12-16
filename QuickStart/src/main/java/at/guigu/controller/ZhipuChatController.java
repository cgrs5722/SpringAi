package at.guigu.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.zhipuai.ZhiPuAiChatOptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("zhipuai")
@RequiredArgsConstructor
public class ZhipuChatController {

    private final ChatModel chatModel;

    /**
     * default Flux<String> stream(String message)

    @GetMapping("/stream/chatModelOne")
    public Flux<String> stream(@RequestParam(name = "query") String query) {
        return chatModel.stream(query);
    }
     */

    /**
     * default Flux<String> stream(Message... messages)
     */
    @GetMapping("/stream/chatModelTwo")
    public Flux<String> stream() {
        SystemMessage systemMessage = new SystemMessage("你是一个有用的AI助手。");
        UserMessage userMessage = new UserMessage("你好，请介绍一下自己。");
        return chatModel.stream(systemMessage, userMessage);
    }

    /**
     * Flux<ChatResponse> stream(Prompt prompt)
     */
    @GetMapping("/stream/chatModelThree")
    public Flux<ChatResponse> stream(@RequestParam(name = "query") String query) {
        // 创建消息列表设置消息message
        SystemMessage systemMessage = new SystemMessage("你是一个有用的AI助手。");
        UserMessage userMessage = new UserMessage(query);
        List<Message> messages = List.of(systemMessage, userMessage);

        // 创建ChatOptions对象设置模型参数
        ZhiPuAiChatOptions zhiPuAiChatOptions = new ZhiPuAiChatOptions();
        zhiPuAiChatOptions.setModel("glm-4.5");
        zhiPuAiChatOptions.setTemperature(0.0);
        zhiPuAiChatOptions.setMaxTokens(15536);
        // 调用模型
        return chatModel.stream(new Prompt(messages, zhiPuAiChatOptions));
    }
}
