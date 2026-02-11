package at.guigu;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@Slf4j
@SpringBootApplication
public class GraphQuickStartApplication {

    public static void main(String[] args) {
        SpringApplication.run(GraphQuickStartApplication.class, args);
        log.info("GraphQuickStartApplication Running...");
    }
}
