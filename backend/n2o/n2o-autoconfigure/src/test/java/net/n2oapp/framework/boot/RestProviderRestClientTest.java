package net.n2oapp.framework.boot;

import net.n2oapp.criteria.dataset.DataSet;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import static net.n2oapp.framework.boot.ObjectMapperConstructor.dataObjectMapper;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class RestProviderRestClientTest {

    @Test
    void preservesN2oJsonFormat() throws IOException {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        RestClient client = new N2oEngineConfiguration().restProviderRestClient(builder);
        var mapper = dataObjectMapper();
        var request = new DataSet("date", new Date(0))
                .add("day", LocalDate.of(2026, 12, 15))
                .add("amount", new BigDecimal("1000.000"))
                .add("items", List.of(mapper.createObjectNode().put("name", "Тест")));
        String url = "https://example.org/items";
        server.expect(requestTo(url))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().bytes(mapper.writeValueAsBytes(request)))
                .andRespond(withSuccess("[{\"id\":1}]", MediaType.valueOf("application/vnd.n2o+json")));

        List<DataSet> response = client.post().uri(url).body(request).retrieve()
                .body(new ParameterizedTypeReference<>() {});

        server.verify();
        assertThat(response).singleElement().satisfies(item -> assertThat(item.getInteger("id")).isEqualTo(1));
    }
}
