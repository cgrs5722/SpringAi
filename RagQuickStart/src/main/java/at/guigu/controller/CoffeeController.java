package at.guigu.controller;

import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/coffee")
@RequiredArgsConstructor
public class CoffeeController {

    // Step1：注入存储到向量数据库的向量存储对象的抽象Bean
    private final VectorStore vectorStore;

    // Step2：注入大语言模型客户端对象
    private final ChatClient chatClient;

    // 注入MCP Server提供的Bean，以便于MCP Client可使用MCP Server
    // 注意：在配置类中已进行了配置，此处写出来是为了演示第二种方式
    private ToolCallbackProvider toolCallbackProvider;

    // Step3：新增数据存储的方法---将csv文件数据存储数据到向量数据库
    @GetMapping("/import")
    public String importCsv() {
        try {
            // Step3-1：读取classpath下的QA.csv文件
            ClassPathResource resource = new ClassPathResource("QA.csv");
            InputStreamReader reader = new InputStreamReader(resource.getInputStream());

            // Step3-2：使用Apache Commons CSV解析CSV文件
            CSVParser csvParser = CSVFormat.DEFAULT
                    .builder()
                    .setHeader()  // 第一行作为标题
                    .setSkipHeaderRecord(true)  // 跳过标题行
                    .build()
                    .parse(reader);

            List<Document> documents = new ArrayList<>();

            // Step3-3：遍历每一行记录，处理后添加到Document对象列表
            for (CSVRecord record : csvParser) {
                // 获取问题和回答字段
                String question = record.get("问题");
                String answer = record.get("回答");

                // 将问题和回答组合成文档内容
                String content = "问题: " + question + "\n回答: " + answer;

                // 创建Document对象
                Document document = new Document(content);

                // 添加到文档列表
                documents.add(document);
            }

            // Step3-4：关闭解析器
            csvParser.close();

            // Step3-5：将文档存入向量数据库
            vectorStore.add(documents);
            return "成功导入 " + documents.size() + " 条记录到向量数据库";
        } catch (IOException e) {
            e.printStackTrace();
            return "导入失败: " + e.getMessage();
        }
    }

    /**
     * Step4：新增的RAG问答接口
     * @param question 用户的问题
     * @return AI基于检索到的信息生成的回答
     */
    @GetMapping("/rag-ask")
    public String ragAskQuestion(@RequestParam("question") String question) {
        // Step4-1：先从向量数据库中检索相关信息
        // 这里会使用RetrievalAugmentationAdvisor自动检索相关文档

        // Step4-2：将问题和检索到的上下文一起发送给AI模型生成回答
        return chatClient.prompt()
                .system("你是向阳咖啡店的服务员，你需要回答用户的问题.")
                .user(question)
                // 给ChatClient配置MCP Server---可大模型会自动使用其提供的工具类
//                .toolCallbacks(toolCallbackProvider.getToolCallbacks()) // 注意：在配置类中已进行了配置，此处写出来是为了演示第二种方式
//                .tools(new TimeTools()) // 给ChatClient配置的原有本地的工具类TimeTools---由于在配置类ChatClientConfig中已经配置了默认的工具类TimeTools，所以这里可以省略
                .call()
                .content();
    }
}
