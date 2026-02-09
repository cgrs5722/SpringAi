package at.guigu.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

    /**
     * 创建一个默认的ChatClient，使用默认的ChatModel
     * 注意：若只有这一个ChatClient，则可省略Bean注解的name/value属性
     */
    @Bean("defaultChatClient")
    public ChatClient defaultChatClient(ChatClient.Builder builder, VectorStore vectorStore, ToolCallbackProvider toolCallbackProvider) {
        // Step1：创建一个检索向量数据库的文档检索器对象
        VectorStoreDocumentRetriever vectorStoreDocumentRetriever = VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore) // 指定存储到向量数据库的向量存储对象
                .topK(3) // 指定返回前3个相似度最高的数据
                .similarityThreshold(0.5) // 相似度阈值---只会返回相似度≥ 0.6 的数据
                .build();
        // Step2：创建一个文档检索器对象的增强拦截器对象---Advisor拦截器主要是对检索进行增强的
        // 作用：在用户提问时，自动从向量数据库中检索相关文档，并将这些文档作为上下文提供给大语言模型
        RetrievalAugmentationAdvisor retrievalAugmentationAdvisor = RetrievalAugmentationAdvisor.builder()
                .documentRetriever(vectorStoreDocumentRetriever) // 指定文档检索器对象
                .build();
        // Step3：在生成的ChatClient的Bean中配置默认增强链RetrievalAugmentationAdvisor
            // 作用：每次提问时，都会自动从向量数据库中获取相关数据，并结合问题一起传给LLM，由LLM进行回答
        return builder
               .defaultAdvisors(retrievalAugmentationAdvisor)
                .defaultToolCallbacks(toolCallbackProvider.getToolCallbacks()) // 给ChatClient配置MCP Server---可大模型会自动使用其提供的工具类
//               .defaultTools(new TimeTools()) // 给ChatClient配置的原有的本地工具类TimeTools，并非MCP Server提供
               .build();
    }
}
