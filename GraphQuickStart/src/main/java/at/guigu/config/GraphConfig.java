package at.guigu.config;

import at.guigu.node.GenerateJokeNode;
import at.guigu.node.EvaluateJokesNode;
import at.guigu.node.OptimizeJokeNode;
import com.alibaba.cloud.ai.graph.*;
import com.alibaba.cloud.ai.graph.action.AsyncEdgeAction;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.HashMap;
import java.util.Map;

import static com.alibaba.cloud.ai.graph.action.AsyncNodeAction.node_async;

@Configuration
@RequiredArgsConstructor
public class GraphConfig {

    @Bean("simpleGraph")
    public CompiledGraph simpleGraph(ChatClient chatClient) throws GraphStateException {
        // Step1：利用键策略工厂定义图中的状态有哪些数据以及这些数据的更新策略
        KeyStrategyFactory keyStrategyFactory = () -> {
            HashMap<String, KeyStrategy> keyStrategyHashMap = new HashMap<>();
            // 用户输入的主题，使用替换策略更新状态
            keyStrategyHashMap.put("topic", new ReplaceStrategy());
            // 笑话，使用替换策略更新状态
            keyStrategyHashMap.put("joke", new ReplaceStrategy());
            // 生成的评价，使用替换策略更新状态
            keyStrategyHashMap.put("evaluate", new ReplaceStrategy());
            return keyStrategyHashMap;
        };

        // Step2：构建Graph工作流
        StateGraph stateGraph = new StateGraph(keyStrategyFactory)
                // 添加节点
                    // 添加笑话生成节点，使用异步方式执行
                .addNode("generate_joke", node_async(new GenerateJokeNode(chatClient)))
                    // 添加笑话评估节点，使用异步方式执行
                .addNode("evaluate_joke", node_async(new EvaluateJokesNode(chatClient)))
                    // 添加笑话优化节点，使用异步方式执行
                .addNode("optimize_joke", node_async(new OptimizeJokeNode(chatClient)))
                // 添加边（普通边和条件边）
                    // 添加从开始节点到笑话生成节点的边
                .addEdge(StateGraph.START, "generate_joke")
                    // 添加从笑话生成节点到笑话评估节点的边
                .addEdge("generate_joke", "evaluate_joke")
                    // 添加从笑话评估节点到笑话优化节点的 条件边
                .addConditionalEdges("evaluate_joke",
                        AsyncEdgeAction.edge_async(state -> state.value("evaluate", "优秀")),
                        Map.of("优秀", StateGraph.END, "不够优秀", "optimize_joke"))
                    // 添加从笑话优化节点到笑话评估节点的边
                .addEdge("optimize_joke", "evaluate_joke");

        // Step3：返回编译后的状态图
        return stateGraph.compile();
    }

}
