package net.n2oapp.framework.test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import net.n2oapp.framework.api.context.ContextEngine;
import org.json.JSONException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.MessageSource;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.main.allow-bean-definition-overriding=true")
class AppConfigTest {
    @LocalServerPort
    private int port;

    @Autowired
    ContextEngine contextEngine;

    @Autowired
    @Qualifier("n2oMessageSource")
    private MessageSource messageSource;

    @BeforeEach
    void setUp() {
        contextEngine.set("username", "testuser");
    }

    @Test
    void registersN2oProperties(@Autowired ConfigurableEnvironment environment) {
        assertTrue(environment.getPropertySources().contains("n2oProperties"));
    }

    @Test
    void servletTest() throws IOException, JSONException {
        ObjectMapper objectMapper = new ObjectMapper();
        ObjectNode expectedNode = (ObjectNode) objectMapper.readTree(this.getClass().getClassLoader().getResourceAsStream("META-INF/config.json"));
        expectedNode.put("username", "testuser");

        String data = RestClient.create("http://localhost:" + port).get().uri("/n2o/config").retrieve().body(String.class);
        JSONAssert.assertEquals(expectedNode.toString(), data, false);
    }

    @Test
    void testMessageSourceConfig() {
        assertEquals("серверный", messageSource.getMessage("n2o.server", null, Locale.forLanguageTag("ru")));
        assertEquals("несистемный", messageSource.getMessage("n2o.system", null, Locale.forLanguageTag("ru")));
    }
}