package net.n2oapp.framework.boot;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.converter.HttpMessageConverters;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Подключается через {@code @Import} в sandbox и автотестах, чтобы сканирование
 * компонентов не меняло JSON-конвертер остальных приложений.
 */
public class N2oMetadataWebMvcConfiguration implements WebMvcConfigurer {

    private final ObjectMapper objectMapper = ObjectMapperConstructor.metaObjectMapper();

    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        return objectMapper;
    }

    @Override
    public void configureMessageConverters(HttpMessageConverters.ServerBuilder builder) {
        builder.withJsonConverter(new N2oJsonHttpMessageConverter(objectMapper));
    }
}
