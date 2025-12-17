package at.guigu.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

    /**
     * 创建一个默认的ChatClient，使用默认的ChatModel
     */
    @Bean("defaultChatClient")
    public ChatClient defaultChatClient(ChatClient.Builder builder) {
        return builder.build();
    }

}
