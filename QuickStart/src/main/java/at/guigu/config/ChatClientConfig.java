package at.guigu.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

    /**
     * 创建一个默认的ChatClient，使用默认的ChatModel
     * 并且指定使用MessageChatMemoryAdvisor进行对话记忆（Chat Memory）的增强
     */
    @Bean("defaultChatClient")
    public ChatClient defaultChatClient(ChatClient.Builder builder) {
        // Step1：创建ChatMemory对象---使用的是其实现类MessageWindowChatMemory
        ChatMemory chatMemory = MessageWindowChatMemory.builder()
                .build();
        // 等同于ChatMemory chatMemory = MessageWindowChatMemory.builder().chatMemoryRepository(new InMemoryChatMemoryRepository()).build();

        // Step2：创建MessageChatMemoryAdvisor对象，并将对话记忆ChatMemory对象注入到Advisor中
        MessageChatMemoryAdvisor messageChatMemoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory).build();

        // Step3：在生成的ChatClient的Bean中配置默认增强链
        return builder.defaultAdvisors(messageChatMemoryAdvisor).build();
    }
}