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

import java.util.List;

@RestController
@RequestMapping("zhipuai")
@RequiredArgsConstructor
public class ZhipuChatController {

    private final ChatModel chatModel;

    @GetMapping("/getChatOptions")
    public ChatResponse chatOptions(@RequestParam(name = "query") String query) {

        // 创建消息列表设置消息message
        SystemMessage systemMessage = new SystemMessage("你是一个有用的AI助手。");
        UserMessage userMessage = new UserMessage(query);
        List<Message> messages = List.of(systemMessage,userMessage);

        // 创建ChatOptions对象设置模型参数
        ZhiPuAiChatOptions zhiPuAiChatOptions = new ZhiPuAiChatOptions();
        zhiPuAiChatOptions.setModel("glm-4.5");
        zhiPuAiChatOptions.setTemperature(0.0);
        zhiPuAiChatOptions.setMaxTokens(15536);

        /* 等同于
        ZhiPuAiChatOptions zhiPuAiChatOptions = ZhiPuAiChatOptions.builder()
                .model("glm-4.5")
                .maxTokens(15536)
                .temperature(0.0)
                .build();
        */
        // 调用模型
        return chatModel.call(new Prompt(messages,zhiPuAiChatOptions));
    }

    @GetMapping("/getChatOptionsText")
    public String chatOptionsText(@RequestParam(name = "query") String query) {

        // 创建消息列表设置消息message
        SystemMessage systemMessage = new SystemMessage("你是一个有用的AI助手。");
        UserMessage userMessage = new UserMessage(query);
        List<Message> messages = List.of(systemMessage,userMessage);

        // 创建ChatOptions对象设置模型参数
        ZhiPuAiChatOptions zhiPuAiChatOptions = new ZhiPuAiChatOptions();
        zhiPuAiChatOptions.setModel("glm-4.5");
        zhiPuAiChatOptions.setTemperature(0.0);
        zhiPuAiChatOptions.setMaxTokens(15536);

        /* 等同于
        ZhiPuAiChatOptions zhiPuAiChatOptions = ZhiPuAiChatOptions.builder()
                .model("glm-4.5")
                .maxTokens(15536)
                .temperature(0.0)
                .build();
        */
        // 调用模型
        ChatResponse chatResponse = chatModel.call(new Prompt(messages, zhiPuAiChatOptions));
        // 返回文本信息
        return chatResponse.getResult().getOutput().getText();
        /* 等同于
        return chatResponse.getResults().get(0).getOutput().getText();
        */
    }
}
