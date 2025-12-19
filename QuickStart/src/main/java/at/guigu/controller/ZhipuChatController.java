package at.guigu.controller;

import at.guigu.advisor.SGCallAdvisor1;
import at.guigu.advisor.SGCallAdvisor2;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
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

    @Resource(name = "defaultChatClient")
    private ChatClient chatClient;

    @GetMapping("/simpleChat")
    public Flux<String> simpleChat(@RequestParam(name = "query") String query) {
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
                .advisors(new SGCallAdvisor1(), new SGCallAdvisor2()) // 配置增强链
                .stream() // 调用大模型并获取流式响应
                .content(); // 获取文本数据
    }
    /*等同于
    @GetMapping("/simpleChat")
    public Flux<String> simpleChat(@RequestParam(name = "query") String query) {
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
                .advisors(new SGCallAdvisor1(), new SGCallAdvisor2()) // 配置增强链
                .stream() // 调用大模型并获取流式数据
                .content(); // 获取文本数据
    }
    */
}
