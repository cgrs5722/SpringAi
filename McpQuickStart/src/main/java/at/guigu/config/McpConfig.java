package at.guigu.config;

import at.guigu.utils.toolcalling.TimeTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpConfig {
    @Bean
    public ToolCallbackProvider weatherTools(TimeTools tools) {
        return  MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }
}