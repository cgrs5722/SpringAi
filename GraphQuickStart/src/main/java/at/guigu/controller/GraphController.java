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

    private final CompiledGraph compiledGraph;

    @GetMapping("/test")
    public Optional<OverAllState> test(){
        return compiledGraph.call(Map.of());
    }
}
