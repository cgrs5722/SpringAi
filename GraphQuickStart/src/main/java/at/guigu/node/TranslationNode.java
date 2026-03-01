package at.guigu.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import java.util.Map;

/**
 * 节点2：翻译节点
 */
@RequiredArgsConstructor
public class TranslationNode implements NodeAction {

    private final ChatClient chatClient;

    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        // Step1:从状态中获取英文句子，如果没有则使用空字符串
        String sentence = state.value("sentence", "");

        // Step2:创建提示模板，定义AI翻译任务
        PromptTemplate promptTemplate = new PromptTemplate("你是一个英语翻译专家，能够对句子进行翻译。要求只返回翻译的结果不要返回其他信息。要翻译的句子:{sentence}");

        // Step3:为模板添加参数
        promptTemplate.add("sentence", sentence);

        // Step4:执行AI调用并获取翻译结果
        String result = chatClient.prompt().user(promptTemplate.render()).call().content();

        // Step5:返回翻译结果，将被合并到工作流状态中
        return Map.of("translation", result);
    }
}
