package at.guigu.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("zhipuai")
@RequiredArgsConstructor
public class ZhipuChatController {

    private final ChatModel chatModel;

    @GetMapping("/message")
    public String message(@RequestParam(name = "query") String query) {
        SystemMessage systemMessage = new SystemMessage("你是一个有用的AI助手。");
        UserMessage userMessage = new UserMessage(query);
        // 调用模型
        return chatModel.call(systemMessage,userMessage);
    }
}
/*
等同于以下curl
curl -X POST "https://open.bigmodel.cn/api/paas/v4/chat/completions" \
-H "Content-Type: application/json" \
-H "Authorization: Bearer YOUR_API_KEY" \
-d '{
    "model": "glm-4.5",
    "messages": [
        {
        "role": "system",
        "content": "你是一个有用的AI助手。"
        },
        {
        "role": "user",
        "content": "你好，请介绍一下自己。"
        }
    ]
}'
*/
