package at.guigu.config;

import com.alibaba.cloud.ai.graph.*;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.Map;
import static com.alibaba.cloud.ai.graph.action.AsyncNodeAction.node_async;

@Configuration
public class GraphConfig {

    @Bean
    public CompiledGraph quickStartGraph() throws GraphStateException {
        // Step1：利用键策略工厂定义图中的状态有哪些数据以及这些数据的更新策略
            // KeyStrategy接口中有三个实现类：ReplaceStrategy、AddStrategy、AppendStrategy
            // 分别对应替换、追加、合并
        KeyStrategyFactory keyStrategyFactory = new KeyStrategyFactory() {
            @Override
            public Map<String, KeyStrategy> apply() {
                return Map.of("input1",new ReplaceStrategy(),
                        "input2",new ReplaceStrategy());
            }
        };

        /* 可直接使用KeyStrategy接口中所定义的静态常量来设置数据的更新策略
        等同于
        KeyStrategyFactory keyStrategyFactory = new KeyStrategyFactory() {
            @Override
            public Map<String, KeyStrategy> apply() {
                return Map.of("input1", KeyStrategy.REPLACE,
                        "input2", KeyStrategy.REPLACE);
            }
        };
        */

        // Step2：创建状态图实例---参数为状态图名称和键策略工厂
        StateGraph stateGraph = new StateGraph("quickStartGraph", keyStrategyFactory);

        // Step3：定义状态图中的节点---参数为节点名称id和节点动作AsyncNodeAction
        /*节点动作AsyncNodeAction是一个接口，分析可知重写其apply方法即可对节点动作进行设计*/
            // Step3-1：定义第一个节点
        stateGraph.addNode("node1", node_async(new NodeAction() {
            // 节点动作：给两个状态赋值
            @Override
            public Map<String, Object> apply(OverAllState state) throws Exception {
                return Map.of("input1",1,
                        "input2",1);
            }
        }));
            // Step3-2：定义第二个节点
        stateGraph.addNode("node2", node_async(new NodeAction() {
            // 节点动作：给两个状态赋值--注意：由于最初设置的两个状态的数据更新策略都是ReplaceStrategy，因此会覆盖掉之前的数据
            @Override
            public Map<String, Object> apply(OverAllState state) throws Exception {
                return Map.of("input1",2,
                        "input2",2);
            }
        }));

        // Step4：定义状态图中的边
        // Step4-2：开始节点指向第一个节点
        stateGraph.addEdge(StateGraph.START,"node1");
        // Step4-2：第一个节点指向第二个节点
        stateGraph.addEdge("node1","node2");
        // Step4-3：第二个节点指向结束节点
        stateGraph.addEdge("node2", StateGraph.END);
        // Step5：返回编译后的状态图
        return stateGraph.compile();
    }
}
