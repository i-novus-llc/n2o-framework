package net.n2oapp.framework.test;

import net.n2oapp.framework.api.data.OperationExceptionHandler;
import net.n2oapp.framework.boot.N2oMongoAutoConfiguration;
import org.camunda.bpm.engine.ProcessEngine;
import org.mockito.Mockito;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.data.redis.autoconfigure.DataRedisAutoConfiguration;
import org.springframework.boot.mongodb.autoconfigure.MongoAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@SpringBootApplication(exclude = {DataRedisAutoConfiguration.class, N2oMongoAutoConfiguration.class,
        MongoAutoConfiguration.class})
public class N2oTestApplication {
    public static void main(String[] args) {
        SpringApplication.run(N2oTestApplication.class, args);
    }

    @Bean
    public ProcessEngine processEngine() {
        return Mockito.mock(ProcessEngine.class);
    }

    @Bean
    @Primary
    public OperationExceptionHandler testOperationExceptionHandler() {
        return new TestOperationExceptionHandler();
    }
}
