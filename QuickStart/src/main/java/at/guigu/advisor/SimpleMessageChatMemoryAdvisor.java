package at.guigu.advisor;

import cn.hutool.core.collection.CollUtil;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;

import java.util.*;

public class SimpleMessageChatMemoryAdvisor implements BaseAdvisor {

    // 模拟一个内存中的会话存储
    private static Map<String, List<Message>> chatMemory = new HashMap<>();
    @Override
    public ChatClientRequest before(ChatClientRequest chatClientRequest, AdvisorChain advisorChain) {
        // 存储历史消息记录
        List<Message> messages = new ArrayList<>();

        // Step1：从上下文中获取会话id
        String conversationId = chatClientRequest.context() // 获取Chat请求（即聊天请求）的上下文容器---即Map集合Map<String, Object>
                .get("conversationId") // 通过上下文容器获取当前用户对应的会话id
                .toString();
        // Step2：通过会话id获取历史对话记录（即历史消息）
        List<Message> hisMessages = chatMemory.get(conversationId);
        // Step3：如果存在历史消息，则添加到包含所有Message的列表messages中
        if (Objects.nonNull(hisMessages) && CollUtil.isNotEmpty(hisMessages)) {
            messages.addAll(hisMessages);
        }

        // Step4：获取用户当前发送的最新消息
        List<Message> currentNewMessages = chatClientRequest.prompt().getInstructions();
        // Step5：将最新的发送消息添加到包含所有Message的列表messages中
        messages.addAll(currentNewMessages);

        // Step6：将包含所有Message的列表messages设置到请求中---及包含所有历史消息及当前用户发送的最新消息
        ChatClientRequest processedChatClientRequest = chatClientRequest.mutate()
                .prompt(chatClientRequest.prompt()
                        .mutate()
                        .messages(messages)
                        .build())
                .build();

        // Step7：将会话存储的消息更新
        chatMemory.put(conversationId, messages);
        return processedChatClientRequest;
    }

    @Override
    public ChatClientResponse after(ChatClientResponse chatClientResponse, AdvisorChain advisorChain) {
        // 存储历史消息记录
        List<Message> messages = new ArrayList<>();

        // Step1：判断是否有响应，若无则直接返回
        if(Objects.isNull(chatClientResponse)){
            return chatClientResponse;
        }

        // Step2：有响应，则从上下文中获取会话id
        String conversationId = chatClientResponse.context() // 获取Chat请求（即聊天请求）的上下文容器---即Map集合Map<String, Object>
                .get("conversationId") // 通过上下文容器获取当前用户对应的会话id
                .toString();
        // Step3：通过会话id查询历史对话记录
        List<Message> hisMessages = chatMemory.get(conversationId);
        // Step4：如果存在历史消息，则添加到包含所有Message的列表messages中
        if (Objects.nonNull(hisMessages) && CollUtil.isNotEmpty(hisMessages)) {
            messages.addAll(hisMessages);
        }

        // Step5：获取模型响应消息
        AssistantMessage assistantMessage = chatClientResponse.chatResponse()
                .getResult()
                .getOutput();
        // Step6：将模型响应消息添加到包含所有Message的列表messages中
        messages.add(assistantMessage);

        // Step7：将会话存储的消息更新
        chatMemory.put(conversationId, messages);
        return chatClientResponse;
    }

    @Override
    public int getOrder() {
        return 0;
    }
}