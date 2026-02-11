package at.guigu.controller;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("graph")
@RequiredArgsConstructor
public class GraphController {

    // 注入已编译的状态图实例对应的Bean
    private final CompiledGraph compiledGraph;

    /**
     * 状态图工作流测试
     * @return 工作流执行完成后的最终状态。
     */
    @GetMapping("/test")
    public Optional<OverAllState> test(){
        // 运行工作流并返回最终状态
        return compiledGraph.call(Map.of());
    }
}
