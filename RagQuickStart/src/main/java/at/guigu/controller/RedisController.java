package at.guigu.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/redis")
@RequiredArgsConstructor
public class RedisController {

    // Step1：注入向量数据库的统一抽象 Bean
    private final VectorStore vectorStore;

    // Step2：新增数据存储的方法
    @GetMapping("/import")
    public void importData(@RequestParam(name = "content") String content) {
        // Step2-1：将数据转为Document对象并存储到Document列表中
        List<Document> documents = List.of(new Document(content));
        // Step2-2：将Document列表添加到向量数据库中
        vectorStore.add(documents);
    }

    // Step3：新增相似度数据检索的方法
    @PostMapping("/search")
    public List<Document> search(@RequestParam("query") String query) {
        // Step3-1：创建SearchRequest对象
        SearchRequest searchRequest = SearchRequest.builder()
                .topK(3) // 指定返回前3个相似度最高的数据
                .query(query) // 用户问题---SpringAI会自动将其转为多维向量，然后去向量数据库中进行相似度检索
                .similarityThreshold(0.6) // 相似度阈值---只会返回相似度≥ 0.6 的数据
                .build();
        // Step3-2：从向量数据库中进行相似度检索并返回文档Document列表
        List<Document> documents = vectorStore.similaritySearch(searchRequest);
        return documents;
    }
}
