package at.guigu.controller;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("graph")
@RequiredArgsConstructor
@Slf4j
public class GraphController {

    // 注入已编译的状态图实例对应的Bean
    private final CompiledGraph compiledGraph;

    /**
     * 运行状态图工作流
     */
    @GetMapping("/graphQuickStart")
    public String graphQuickStart(){
        // 运行状态图工作流并返回最终状态
        Optional<OverAllState> overAllState = compiledGraph.call(Map.of());
        log.info("GraphController graphQuickStart overAllState:{}", overAllState);
        return "OK";
    }
}
