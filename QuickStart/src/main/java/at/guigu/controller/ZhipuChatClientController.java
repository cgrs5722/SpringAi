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

/**
 * 注意：
 * 1.Pet pet = new Dog(); Dog dog = (Dog) pet; --- 可强转成功
 * 2.Pet pet = new Pet(); Dog dog = (Dog) pet; --- 强转失败，会抛出ClassCastException
 * 以上两点是SystemPromptTemplate无法使用builder生成实例的原因
 */
@RestController
@RequestMapping("/chatclient")
public class ZhipuChatClientController {

    @Resource(name = "defaultChatClient")
    private ChatClient chatClient;

    @GetMapping("/promptTemplate")
    public Book getEntityResponse(@RequestParam(name = "systemPrompt") String systemPrompt, @RequestParam(name = "name") String name, @RequestParam(name = "voice") String voice, @RequestParam(name = "userQuestion") String userQuestion) {
        // Step1：配置模型参数
        ZhiPuAiChatOptions chatOptions = ZhiPuAiChatOptions.builder()
                .maxTokens(15536)
                .temperature(0.0)
                .model("glm-4.5")
                .build();
        // Step2：配置提示词模板对应的消息
        // Step2-1：配置系统提示词模板
        SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate("你是一个{systemPrompt}，你的名字是{name}");
        // Step2-2：根据系统提示词模板生成完整的系统消息
        SystemMessage systemMessage = (SystemMessage) systemPromptTemplate.createMessage(Map.of("systemPrompt", systemPrompt, "name", name));
        // Step2-3：配置用户提示词模板
        PromptTemplate userPrompt = new PromptTemplate("请用{voice}的风格回答问题：{userQuestion}");
        // Step2-4：根据用户提示词模板生成完整的用户消息
        UserMessage userMessage = (UserMessage) userPrompt.createMessage(Map.of("voice", voice, "userQuestion", userQuestion));

        // Step3：模型调用并返回
        return chatClient.prompt() // 数组类型字段`messages`和模型参数共同组成了Prompt，因此可借助prompt来配置模型参数和消息
                .messages(systemMessage, userMessage) // 配置用户消息及系统消息
                .options(chatOptions) // 配置模型参数
                .call() // 模型调用
                .entity(Book.class); // 将模型返回数据映射到实体类Book中响应返回
    }

    /**
     * createMessage
     * 等同于
     */
    @GetMapping("/getEntityResponse1")
    public Book getEntityResponse1(@RequestParam(name = "systemPrompt") String systemPrompt, @RequestParam(name = "name") String name, @RequestParam(name = "voice") String voice, @RequestParam(name = "userQuestion") String userQuestion) {

        // Step1：配置模型参数
        ZhiPuAiChatOptions chatOptions = ZhiPuAiChatOptions.builder()
                .maxTokens(15536)
                .temperature(0.0)
                .model("glm-4.5")
                .build();

        // Step2：配置提示词模板对应的消息
            // Step2-1：配置系统提示词模板（即SystemPromptTemplate）
        SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate("你是一个{systemPrompt}，你的名字是{name}");
            // Step2-2：根据系统提示词模板生成完整的系统消息（即SystemMessage）
        SystemMessage systemMessage = (SystemMessage) systemPromptTemplate.createMessage(Map.of("systemPrompt", systemPrompt, "name", name));
            // Step2-2：配置用户提示词模板对应的消息（即UserMessage）
        UserMessage userMessage = (UserMessage) PromptTemplate.builder()
                .template("请用{voice}的风格回答问题：{userQuestion}")
                .build()
                .createMessage(Map.of("voice", voice, "userQuestion", userQuestion));

        // Step3：配置提示词
        Prompt prompt = new Prompt(List.of(systemMessage, userMessage), chatOptions);

        // Step4：模型调用并返回
        return chatClient.prompt(prompt)
                // 调用大模型
                .call()
                .entity(Book.class); // 将模型返回数据映射到实体类Book中响应返回
    }


    /*--------------------------上述两个方法使用的是createMessage，下述方法使用的是add-----------------------------------------------------------*/

    /**
     * add
     * 等同于
     */
    @GetMapping("/getEntityResponse2")
    public Book getEntityResponse2(@RequestParam(name = "systemPrompt") String systemPrompt, @RequestParam(name = "name") String name, @RequestParam(name = "voice") String voice, @RequestParam(name = "userQuestion") String userQuestion) {

        // Step1：配置模型参数
        ZhiPuAiChatOptions chatOptions = ZhiPuAiChatOptions.builder()
                .maxTokens(15536)
                .temperature(0.0)
                .model("glm-4.5")
                .build();

        // Step2：配置提示词模板
            // Step2-1：配置系统提示词模板（即SystemPromptTemplate）
        SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate("你是一个{systemPrompt}，你的名字是{name}");
        // 等同于SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate("你是一个{systemPrompt}，你的名字是{name}");
            // Step2-2：为系统提示词模板添加参数
        systemPromptTemplate.add("systemPrompt", systemPrompt);
        systemPromptTemplate.add("name", name);
            // Step2-3：配置用户提示词模板
        PromptTemplate promptTemplate = PromptTemplate.builder()
                .template("请用{voice}的风格回答问题：{userQuestion}")
                .build();
        // 等同于PromptTemplate promptTemplate = new PromptTemplate("请用{voice}的风格回答问题：{userQuestion}");
            // Step2-2：为用户提示词模板添加参数
        promptTemplate.add("voice", voice);
        promptTemplate.add("userQuestion", userQuestion);

        // Step3：模型调用并返回
            // PromptTemplate中的render()：将模板中的占位符（如 {name}）替换为实际参数值并生成最终的提示文本。
        return chatClient.prompt() // 数组类型字段`messages`和模型参数共同组成了Prompt，因此可借助prompt来配置模型参数和消息
                .system(systemPromptTemplate.render()) // 配置系统提示消息
                .user(promptTemplate.render()) // 配置用户提示消息
                .options(chatOptions) // 配置模型参数
                .call() // 模型调用
                .entity(Book.class); // 将模型返回数据映射到实体类Book中响应返回
    }
}
