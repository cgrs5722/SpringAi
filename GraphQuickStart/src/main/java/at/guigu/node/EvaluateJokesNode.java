package at.guigu.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import java.util.Map;

/**
 * 节点2：笑话评估节点
 * 注意：
 * 1.由于该节点需要借助模型进行笑话评估，因此需要依赖注入ChatClient
 * 2.若某节点不需借助大模型，只需进行一些其它操作则可不注入ChatClient。（即根据实际情况决定是否注入）
 * 3.Pet pet = new Dog(); Dog dog = (Dog) pet; --- 可强转成功
 * 4.Pet pet = new Pet(); Dog dog = (Dog) pet; --- 强转失败，会抛出ClassCastException
 * 以上3、4点是SystemPromptTemplate无法使用builder生成实例的原因
 * 5.String中的trim()方法：去除字符串首尾的空白字符（包括空格、制表符、换行符等）
 */
@RequiredArgsConstructor
public class EvaluateJokesNode implements NodeAction {

    // Step1：依赖注入ChatClient
    private final ChatClient chatClient;

    // Step2：重写apply方法--节点业务逻辑均在该方法中定义
    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        // Step1:从状态中获取指定key的值，如果没有则使用空字符串""
        // 注意：该key（即sentence）是前一个节点合并到状态中的数据
        String joke = state.value("joke", "");

        // Step2:创建提示词模板，定义AI任务
            // Step2-1:系统提示词模板
        SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate("你是一个笑话评分专家，能够基于笑话的搞笑程度给出0到10的打分。然后基于分数进行评价。" +
                "如果大于等于5分评价:优秀 否则评价:不够优秀\n" +
                "要求结果只返回最后的评价，不要其他信息。");
            // Step2-2:用户提示词模板
        PromptTemplate promptTemplate = PromptTemplate.builder()
                .template("要评分的笑话:{joke}")
                .build();
        // 等同于PromptTemplate promptTemplate1 = new PromptTemplate("要评分的笑话:{joke}");
            // Step2-2:为用户提示词模板添加参数
        promptTemplate.add("joke", joke);

        // Step3:模型调用并获取结果
            // PromptTemplate中的render()：将模板中的占位符（如 {name}）替换为实际参数值并生成最终的提示文本。
        String evaluateResult = chatClient.prompt()
                .system(systemPromptTemplate.render())
                .user(promptTemplate.render())
                .call()
                .content();

        // Step4:返回结果（注意：会将结果自动合并到工作流的状态中）
        return Map.of("evaluate", evaluateResult.trim());
    }

    /**
     * 等同于
     */
    public Map<String, Object> apply1(OverAllState state) throws Exception {
        // Step1:从状态中获取指定key的值，如果没有则使用空字符串""
        // 注意：该key（即sentence）是前一个节点合并到状态中的数据
        String joke = state.value("joke", "");

        // Step2:创建提示词模板对应的系统消息
            // Step2-1:创建系统提示词模板（即SystemPromptTemplate）
        SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate("你是一个笑话评分专家，能够基于笑话的搞笑程度给出0到10的打分。然后基于分数进行评价。" +
                "如果大于等于5分评价:优秀 否则评价:不够优秀\n" +
                "要求结果只返回最后的评价，不要其他信息。");
            // Step2-2：通过系统提示词模板生成完整系统消息（即SystemMessage）
        SystemMessage systemMessage = (SystemMessage) systemPromptTemplate.createMessage();

        // Step3:创建用户提示词模板
        PromptTemplate promptTemplate = PromptTemplate.builder()
                .template("要评分的笑话:{joke}")
                .build();
        // 等同于PromptTemplate promptTemplate1 = new PromptTemplate("要评分的笑话:{joke}");

        // Step4:为用户提示词模板添加参数
        promptTemplate.add("joke", joke);

        // Step5:模型调用并获取结果
        // PromptTemplate中的render()：将模板中的占位符（如 {name}）替换为实际参数值并生成最终的提示文本。
        String evaluateResult = chatClient.prompt()
                .messages(systemMessage)
                .user(promptTemplate.render())
                .call()
                .content();

        // Step6:返回结果（注意：会将结果自动合并到工作流的状态中）
        return Map.of("evaluate", evaluateResult.trim());
    }

    /**
     * 等同于
     */
    public Map<String, Object> apply2(OverAllState state) throws Exception {
        // Step1:从状态中获取指定key的值，如果没有则使用空字符串""
        // 注意：该key（即sentence）是前一个节点合并到状态中的数据
        String joke = state.value("joke", "");

        // Step2:创建提示词模板对应的类型消息
            // Step2-1:创建系统提示词模板
        SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate("你是一个笑话评分专家，能够基于笑话的搞笑程度给出0到10的打分。然后基于分数进行评价。" +
                "如果大于等于5分评价:优秀 否则评价:不够优秀\n" +
                "要求结果只返回最后的评价，不要其他信息。");
            // Step2-2:通过系统提示词模板生成完整系统消息
        SystemMessage systemMessage = (SystemMessage) systemPromptTemplate.createMessage();
            // Step2-3:创建用户提示词模板
        PromptTemplate promptTemplate = new PromptTemplate("要评分的笑话:{joke}");
            // Step2-4:通过状态中的数据及用户提示词模板生成完整用户消息
        UserMessage userMessage = (UserMessage) promptTemplate.createMessage(Map.of("joke", joke));

        // Step3:模型调用并获取结果
        String evaluateResult = chatClient.prompt()
                .messages(systemMessage, userMessage)
                .call()
                .content();

        // Step4:返回结果（注意：会将结果自动合并到工作流的状态中）
        return Map.of("evaluate", evaluateResult.trim());
    }

    /**
     * 等同于
     */
    public Map<String, Object> apply3(OverAllState state) throws Exception {
        // Step1:从状态中获取指定key的值，如果没有则使用空字符串""
        // 注意：该key（即sentence）是前一个节点合并到状态中的数据
        String joke = state.value("joke", "");

        // Step2:创建提示词模板对应的类型消息
            // Step2-1:创建系统提示词模板（即SystemPromptTemplate）
        SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate("你是一个笑话评分专家，能够基于笑话的搞笑程度给出0到10的打分。然后基于分数进行评价。" +
                "如果大于等于5分评价:优秀 否则评价:不够优秀\n" +
                "要求结果只返回最后的评价，不要其他信息。");
            // Step2-2：通过系统提示词模板生成完整系统消息（即SystemMessage）
        SystemMessage systemMessage = (SystemMessage) systemPromptTemplate.createMessage();
            // Step2-3:创建用户提示词模板对应的用户消息（即UserMessage）
        UserMessage userMessage = (UserMessage) PromptTemplate.builder()
                .template("要评分的笑话:{joke}")
                .build()
                .createMessage(Map.of("joke", joke));

        // Step3:模型调用并获取结果
        String evaluateResult = chatClient.prompt()
                .messages(systemMessage, userMessage)
                .call()
                .content();

        // Step4:返回结果（注意：会将结果自动合并到工作流的状态中）
        return Map.of("evaluate", evaluateResult.trim());
    }

}
