package at.guigu.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import java.util.Map;

@RequiredArgsConstructor
public class SentenceConstructionNode implements NodeAction {

    private final ChatClient chatClient;

    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        // Step1:从状态中获取用户输入的单词，如果没有则使用空字符串
        String word = state.value("word", "");

        // Step2:创建提示模板，定义AI任务
        PromptTemplate promptTemplate = new PromptTemplate("你是一个英语造句专家，能够基于给定的单词进行造句。" +
                "要求只返回最终造好的句子，不要返回其他信息。 给定的单词:{word}");

        // Step3:为模板添加参数
        promptTemplate.add("word", word);

        // Step4:执行AI调用并获取结果
        String result = this.chatClient.prompt().user(promptTemplate.render()).call().content();

        // Step5:返回结果，将被合并到工作流状态中
        return Map.of("sentence", result);
    }
}
