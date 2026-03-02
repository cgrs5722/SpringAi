package at.guigu.controller;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import lombok.RequiredArgsConstructor;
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

    private final CompiledGraph compiledGraph;

    @GetMapping("/invoke")
    public Map<String, Object> invoke(@RequestParam(name = "topic") String topic) throws GraphRunnerException {
        // 执行Graph工作流，传入初始状态(包含用户输入的主题)
        Optional<OverAllState> overAllStateOptional = this.compiledGraph.call(Map.of("topic", topic));

        // 返回执行结果，如果执行失败则返回空Map
        return overAllStateOptional.map(OverAllState::data).orElse(Map.of());
    }

}
