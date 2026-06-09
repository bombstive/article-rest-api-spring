package ie.server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "ie.server")
public class ArticleApiApplication {

    private static final Logger logger = LoggerFactory.getLogger(ArticleApiApplication.class);

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(ArticleApiApplication.class);
        app.run(args);

        logger.info("Article API application started successfully!");
    }
}
