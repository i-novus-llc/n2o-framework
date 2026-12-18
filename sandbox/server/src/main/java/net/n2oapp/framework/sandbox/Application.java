package net.n2oapp.framework.sandbox;

import net.n2oapp.framework.boot.N2oFrameworkAutoConfiguration;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.actuate.endpoint.OperationResponseBody;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.http.converter.autoconfigure.ServerHttpMessageConvertersCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.core.ResolvableType;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import tools.jackson.databind.json.JsonMapper;

@SpringBootApplication(exclude = {N2oFrameworkAutoConfiguration.class})
@Import({N2oSandboxConfiguration.class})
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    // Ответы Actuator должен обрабатывать Jackson 3 до выбора конвертера метаданных N2O.
    @Bean
    ServerHttpMessageConvertersCustomizer actuatorMessageConverter(JsonMapper mapper) {
        return builder -> builder.addCustomConverter(new JacksonJsonHttpMessageConverter(mapper) {
            @Override
            public boolean canRead(ResolvableType type, @Nullable MediaType mediaType) {
                return false;
            }

            @Override
            public boolean canWrite(ResolvableType type, Class<?> valueClass, @Nullable MediaType mediaType) {
                return OperationResponseBody.class.isAssignableFrom(valueClass) && super.canWrite(type, valueClass, mediaType);
            }
        });
    }
}
