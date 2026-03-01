package at.guigu.config;

import at.guigu.node.SentenceConstructionNode;
import at.guigu.node.TranslationNode;
import com.alibaba.cloud.ai.graph.*;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.HashMap;
import static com.alibaba.cloud.ai.graph.action.AsyncNodeAction.node_async;

@Configuration
@RequiredArgsConstructor
public class GraphConfig {

    @Bean("simpleGraph")
    public CompiledGraph simpleGraph(ChatClient chatClient) throws GraphStateException {
        // Step1：利用键策略工厂定义图中的状态有哪些数据以及这些数据的更新策略
        KeyStrategyFactory keyStrategyFactory = () -> {
            HashMap<String, KeyStrategy> keyStrategyHashMap = new HashMap<>();
            // 用户输入的单词，使用替换策略更新状态
            keyStrategyHashMap.put("word", new ReplaceStrategy());
            // 生成的句子，使用替换策略更新状态
            keyStrategyHashMap.put("sentence", new ReplaceStrategy());
            // 翻译结果，使用替换策略更新状态
            keyStrategyHashMap.put("translation", new ReplaceStrategy());
            return keyStrategyHashMap;
        };

        // Step2：构建Graph工作流
        StateGraph stateGraph = new StateGraph(keyStrategyFactory)
                // 添加造句节点，使用异步方式执行
                .addNode("sentence_construction", node_async(new SentenceConstructionNode(chatClient)))
                // 添加从开始节点到造句节点的边
                .addEdge(StateGraph.START, "sentence_construction")
                // 添加翻译节点，使用异步方式执行
                .addNode("translation", node_async(new TranslationNode(chatClient)))
                // 添加从造句节点到翻译节点的边
                .addEdge("sentence_construction", "translation")
                // 添加从翻译节点到结束节点的边
                .addEdge("translation", StateGraph.END);

        // Step3：返回编译后的状态图
        return stateGraph.compile();
    }

}
