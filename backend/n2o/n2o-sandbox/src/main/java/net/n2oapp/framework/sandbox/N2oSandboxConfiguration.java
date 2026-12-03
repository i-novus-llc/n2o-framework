package net.n2oapp.framework.sandbox;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import net.n2oapp.framework.access.data.SecurityProvider;
import net.n2oapp.framework.api.rest.ControllerFactory;
import net.n2oapp.framework.api.ui.AlertMessageBuilder;
import net.n2oapp.framework.api.ui.AlertMessagesConstructor;
import net.n2oapp.framework.boot.*;
import net.n2oapp.framework.sandbox.engine.SandboxTestDataProviderEngine;
import net.n2oapp.framework.sandbox.file_storage.FileStorage;
import net.n2oapp.framework.sandbox.file_storage.FileStorageOnDisk;
import net.n2oapp.framework.sandbox.file_storage.S3FileStorage;
import net.n2oapp.framework.sandbox.view.SandboxApplicationBuilderConfigurer;
import net.n2oapp.framework.sandbox.view.SandboxContext;
import net.n2oapp.framework.ui.controller.N2oControllerFactory;
import net.n2oapp.framework.ui.controller.action.SetController;
import net.n2oapp.framework.ui.controller.query.GetController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.core.env.PropertyResolver;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.web.servlet.config.annotation.CorsRegistration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

/**
 * Конфигурация Sandbox
 */
@Configuration
@Import({N2oMessagesConfiguration.class,
        N2oContextConfiguration.class,
        N2oEnvironmentConfiguration.class,
        N2oMetadataConfiguration.class,
        N2oEngineConfiguration.class})
@EnableJpaRepositories
@EnableAutoConfiguration
@EnableCaching
@ComponentScan(basePackages = {"net.n2oapp.framework.sandbox", "net.n2oapp.framework.autotest.cases"})
public class N2oSandboxConfiguration {

    @Value("${s3.access-key:#{null}}")
    private String accessKey;
    @Value("${s3.secret-key:#{null}}")
    private String secretKey;
    @Value("${s3.url:#{null}}")
    private String endpoint;
    @Value("${s3.region:#{null}}")
    private String region;
    @Value("${s3.bucket:#{null}}")
    private String bucket;

    @Value("${cors.allowed-origins:#{null}}")
    private String[] allowedOrigins;
    @Value("${cors.allowed-methods:GET,OPTIONS}")
    private String[] allowedMethods;
    @Value("${cors.allowed-headers:*}")
    private String[] allowedHeaders;
    @Value("${cors.exposed-headers:#{null}}")
    private String[] exposedHeaders;
    @Value("${cors.allow-credentials:#{false}}")
    private Boolean allowCredentials;

    @Bean
    public ObjectMapper objectMapper() {
        return ObjectMapperConstructor.metaObjectMapper();
    }

    @Bean
    public WebMvcConfigurer mvcConfigurer() {
        return new WebMvcConfigurer() {

            @Override
            public void addResourceHandlers(ResourceHandlerRegistry registry) {
                registry.addResourceHandler("/view/*/static/**")
                        .addResourceLocations("/static/")
                        .resourceChain(true)
                        .addResolver(new WebStaticResolver("META-INF/resources"));
            }

            @Override
            public void addCorsMappings(CorsRegistry registry) {
                // CORS включается только если указано свойство cors.allowed-origins
                if (allowedOrigins != null) {
                    CorsRegistration corsRegistration = registry.addMapping("/**")
                            .allowedMethods(allowedMethods)
                            .allowedHeaders(allowedHeaders)
                            .allowCredentials(allowCredentials);

                    corsRegistration.allowedOrigins(allowedOrigins);

                    if (exposedHeaders != null)
                        corsRegistration.exposedHeaders(exposedHeaders);
                }
            }
        };
    }

    @Bean
    public ControllerFactory controllerFactory(Map<String, SetController> setControllers,
                                               Map<String, GetController> getControllers) {
        Map<String, Object> controllers = new HashMap<>();
        controllers.putAll(setControllers);
        controllers.putAll(getControllers);
        return new N2oControllerFactory(controllers);
    }

    @Bean
    public AlertMessageBuilder alertMessageBuilder(@Qualifier("n2oMessageSourceAccessor") MessageSourceAccessor messageSourceAccessor,
                                                   PropertyResolver propertyResolver) {
        return new AlertMessageBuilder(messageSourceAccessor, propertyResolver);
    }

    @Bean
    @ConditionalOnMissingBean
    public AlertMessagesConstructor alertMessagesConstructor(AlertMessageBuilder messageBuilder) {
        return new SandboxAlertMessagesConstructor(messageBuilder);
    }

    @Bean
    public HttpSessionListener httpSessionListener() {
        return new HttpSessionListener() {

            @Autowired
            private SandboxTestDataProviderEngine dataProviderEngine;

            @Autowired
            private SandboxContext sandboxContext;

            @Override
            public void sessionDestroyed(HttpSessionEvent se) {
                HttpSession session = se.getSession();
                dataProviderEngine.deleteSessionDataSets(session);
                sandboxContext.deleteSessionProjectsProperties(session);
            }
        };
    }

    @Bean
    @ConditionalOnProperty(name = "s3.url")
    public FileStorage s3FileStorage(S3Client s3Client) {
        return new S3FileStorage(s3Client, bucket);
    }

    @Bean
    @ConditionalOnProperty(name = "s3.url")
    public S3Client s3Client() {
        return S3Client.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)))
                .build();
    }

    @Bean
    @ConditionalOnMissingBean
    public FileStorage fileStorageOnDisk() {
        return new FileStorageOnDisk();
    }

    @Bean
    @ConditionalOnMissingBean
    public SandboxApplicationBuilderConfigurer sandboxApplicationBuilderConfigurer(SecurityProvider securityProvider,
                                                                                   FileStorage fileStorage) {
        return new SandboxApplicationBuilderConfigurer(securityProvider, fileStorage);
    }
}
