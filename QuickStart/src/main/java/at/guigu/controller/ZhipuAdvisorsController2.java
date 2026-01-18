package at.guigu.controller;

import at.guigu.advisor.SimpleMessageChatMemoryAdvisor;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.zhipuai.ZhiPuAiChatOptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 本类是对ZhipuAdvisorsController类的进一步优化
 *
 */
@RestController
@RequestMapping("zhipuai")
@RequiredArgsConstructor
public class ZhipuAdvisorsController2 {

    @Resource(name = "defaultChatClient")
    private ChatClient chatClient;

    @GetMapping("/simpleMessageChatMemoryAdvisor2")
    public String simpleMessageChatMemoryAdvisor2(@RequestParam(name = "query") String query, @RequestParam(name = "conversationId") String conversationId) {
        // 配置模型参数
        ZhiPuAiChatOptions chatOptions = ZhiPuAiChatOptions.builder()
                .maxTokens(15536)
                .temperature(0.0)
                .model("glm-4.5")
                .build();

        return chatClient.prompt() // 数组类型字段`messages`和模型参数共同组成了Prompt，因此可借助prompt来配置模型参数和消息
                .system("你是一个有用的AI助手。") // 配置消息message的角色role为system，并设置提示词
                .user(query) // 配置消息message的角色role为user，并设置提示词
                .options(chatOptions) // 配置模型参数
                .advisors(advisorSpec -> {
                    advisorSpec.param("conversationId",conversationId); // 将前端传入的当前用户的会话id存入当前Chat请求（即聊天请求）的上下文容器
                    advisorSpec.advisors((new SimpleMessageChatMemoryAdvisor())); // // 配置增强链
                })
                .call() // 模型调用
                .content(); // 获取文本数据
    }
    /*等同于
    @GetMapping("/simpleMessageChatMemoryAdvisor2")
    public String simpleMessageChatMemoryAdvisor2(@RequestParam(name = "query") String query) {
        // 配置messages
        SystemMessage systemMessage = new SystemMessage("你是一个有用的AI助手。");
        UserMessage userMessage = new UserMessage(query);

        // 配置模型参数
        ZhiPuAiChatOptions chatOptions = ZhiPuAiChatOptions.builder()
                .model("glm-4.5")
                .maxTokens(15536)
                .temperature(0.0)
                .build();

        Prompt prompt = new Prompt(List.of(systemMessage, userMessage), chatOptions);
        return chatClient.prompt(prompt)
                .advisors(advisorSpec -> {
                    advisorSpec.param("conversationId",conversationId); // 将前端传入的当前用户的会话id存入当前Chat请求（即聊天请求）的上下文容器
                    advisorSpec.advisors((new SimpleMessageChatMemoryAdvisor())); // 配置增强链
                })
                // 调用大模型
                .call()
                .content(); // 获取文本数据
    }
    */
}