package at.guigu.advisor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import reactor.core.publisher.Flux;

@Slf4j
public class SGCallAdvisor2 implements StreamAdvisor {

    /**
     * @param chatClientRequest 模型调用的请求对象
     * @param streamAdvisorChain 增强链,可以用来放行AI请求到下一个Advisor
     * @return 返回响应给上一个advisor
     */
    @Override
    public Flux<ChatClientResponse> adviseStream(ChatClientRequest chatClientRequest, StreamAdvisorChain streamAdvisorChain) {
        log.info("SGCallAdvisor2 增强请求");
        /*--------增强请求逻辑代码---------*/
        Flux<ChatClientResponse> chatClientResponseFlux = streamAdvisorChain.nextStream(chatClientRequest) // 放行请求到下一个advisor，并接收下一个advisor传来的响应
//                .doOnNext(response -> log.info("SGCallAdvisor2 处理单个响应"))
                .doOnComplete(() -> log.info("SGCallAdvisor2 响应流完成"));
        /*--------响应处理逻辑代码---------*/
        return chatClientResponseFlux;
    }

    /**
     * @return 当前advisor的自定义名称
     */
    @Override
    public String getName() {
        return "SGCallAdvisor2";
    }

    /**
     * return 当前advisor在Advisor链中的自定义执行顺序排名
     */
    @Override
    public int getOrder() {
        return 1;
    }
}
