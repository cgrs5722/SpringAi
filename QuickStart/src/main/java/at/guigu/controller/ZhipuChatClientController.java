package at.guigu.controller;

import at.guigu.entity.Book;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.zhipuai.ZhiPuAiChatOptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/chatclient")
public class ZhipuChatClientController {

    @Resource(name = "defaultChatClient")
    private ChatClient chatClient;

    @GetMapping("/getEntityResponse")
    public Book getEntityResponse(@RequestParam(name = "query") String query) {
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
                .call() // 模型调用
                .entity(Book.class); // 将模型返回数据映射到实体类Book中响应返回
    }

    /*等同于
    @GetMapping("/getEntityResponse")
    public Book getEntityResponse(@RequestParam(name = "query") String query) {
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
                // 调用大模型
                .call()
                .entity(Book.class); // 将模型返回数据映射到实体类Book中响应返回
    }
    */
}
