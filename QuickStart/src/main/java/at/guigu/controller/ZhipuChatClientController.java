package at.guigu.controller;

import at.guigu.entity.Book;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.zhipuai.ZhiPuAiChatOptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/chatclient")
public class ZhipuChatClientController {

    @Resource(name = "defaultChatClient")
    private ChatClient chatClient;

    @GetMapping("/promptTemplate")
    public Book getEntityResponse(@RequestParam(name = "systemPrompt") String systemPrompt, @RequestParam(name = "name") String name, @RequestParam(name = "voice") String voice, @RequestParam(name = "userQuestion") String userQuestion) {
        // 配置模型参数
        // 配置模型参数
        ZhiPuAiChatOptions chatOptions = ZhiPuAiChatOptions.builder()
                .maxTokens(15536)
                .temperature(0.0)
                .model("glm-4.5")
                .build();
        // 系统提示词
        SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate("你是一个{systemPrompt}，你的名字是{name}");
        // 根据系统提示词生成完整系统消息
        SystemMessage systemMessage = (SystemMessage) systemPromptTemplate.createMessage(Map.of("systemPrompt", systemPrompt, "name", name));
        // 用户提示词
        PromptTemplate userPrompt = new PromptTemplate("请用{voice}的风格回答问题：{userQuestion}");
        // 根据用户提示词生成完整用户消息
        UserMessage userMessage = (UserMessage) userPrompt.createMessage(Map.of("voice", voice, "userQuestion", userQuestion));

        return chatClient.prompt() // 数组类型字段`messages`和模型参数共同组成了Prompt，因此可借助prompt来配置模型参数和消息
                .messages(systemMessage, userMessage) // 配置用户消息及系统消息
                .options(chatOptions) // 配置模型参数
                .call() // 模型调用
                .entity(Book.class); // 将模型返回数据映射到实体类Book中响应返回
    }

    /*等同于
    @GetMapping("/getEntityResponse")
    public Book getEntityResponse(@RequestParam(name = "query") String query) {
        // 配置messages
        SystemMessage systemMessage = (SystemMessage) SystemPromptTemplate.builder()
                .template("你是一个{systemPrompt}，你的名字是{name}")
                .build()
                .createMessage(Map.of("systemPrompt", systemPrompt, "name", name));

        UserMessage userMessage = (UserMessage) PromptTemplate.builder()
                .template("请用{voice}的风格回答问题：{userQuestion}")
                .build()
                .createMessage(Map.of("voice", voice, "userQuestion", userQuestion));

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
