package at.guigu.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import java.util.Map;

/**
 * 节点1：造句节点
 * 注意：
 * 1.由于该节点需要借助模型进行造句，因此需要依赖注入ChatClient
 * 2.若某节点不需借助大模型，只需进行一些其它操作则可不注入ChatClient。（即根据实际情况决定是否注入）
 */
@RequiredArgsConstructor
public class SentenceConstructionNode implements NodeAction {

    // Step1：依赖注入ChatClient
    private final ChatClient chatClient;

    // Step2：重写apply方法--节点业务逻辑均在该方法中定义
    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        // Step2-1:从状态OverAllState中获取指定key的值，如果没有则使用空字符串""
        // 注意：key是由我们在
        String word = state.value("word", "");

        // Step2:创建提示模板，定义AI任务
        PromptTemplate promptTemplate = new PromptTemplate("你是一个英语造句专家，能够基于给定的单词进行造句。" +
                "要求只返回最终造好的句子，不要返回其他信息。 给定的单词:{word}");

        // Step3:为模板添加参数
        promptTemplate.add("word", word);

        // Step4:执行AI调用并获取结果
        String result = chatClient.prompt().user(promptTemplate.render()).call().content();

        // Step5:返回结果，将被合并到工作流状态中
        return Map.of("sentence", result);
    }
}
