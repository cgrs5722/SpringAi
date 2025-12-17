package at.guigu.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.zhipuai.ZhiPuAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

    /**
     * 创建一个自定义的ChatClient，使用自定义的ChatModel
     * 使用智谱AI模型
     */
    @Bean("zhipuChatClient")
    public ChatClient zhipuChatClient(ZhiPuAiChatModel chatModel) {
        return ChatClient.builder(chatModel)
                .build();
    }

    /**
     * 创建一个自定义的ChatClient，使用自定义的ChatModel
     * 使用DeepSeek模型
     */
    @Bean("deepSeekChatClient")
    public ChatClient deepSeekChatClient(DeepSeekChatModel chatModel) {
        return ChatClient.builder(chatModel)
                .build();
    }
}