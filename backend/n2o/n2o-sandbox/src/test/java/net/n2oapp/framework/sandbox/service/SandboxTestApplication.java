package net.n2oapp.framework.sandbox.service;

import net.n2oapp.framework.boot.N2oMongoAutoConfiguration;
import net.n2oapp.framework.boot.stomp.N2oWebSocketController;
import org.mockito.Mockito;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.data.redis.autoconfigure.DataRedisAutoConfiguration;
import org.springframework.boot.mongodb.autoconfigure.MongoAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"net.n2oapp.framework.sandbox.service", "net.n2oapp.framework.migrate"})
@EnableAutoConfiguration(exclude = {DataRedisAutoConfiguration.class,
        N2oMongoAutoConfiguration.class,
        MongoAutoConfiguration.class
})
public class SandboxTestApplication {

    public static void main(String[] args) {
        SpringApplication.run(SandboxTestApplication.class, args);
    }

    @Bean
    public N2oWebSocketController n2oWebSocketController() {
        return Mockito.mock(N2oWebSocketController.class);
    }
}
