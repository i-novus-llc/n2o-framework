package net.n2oapp.framework.engine.data.rest;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpRequest;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.mock.http.client.MockClientHttpRequest;
import org.springframework.mock.http.client.MockClientHttpResponse;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.nio.charset.StandardCharsets;

/**
 * Тестовая обёртка над RestClient: подменяет транспорт мок-запросом и хранит
 * последний запрос, чтобы тест мог проверить URL, заголовки и тело запроса
 */
public class TestRestClient implements ClientHttpRequestFactory {

    private final ClientHttpResponse mockResponse;
    private String query;
    private MockClientHttpRequest lastRequest;
    private final RestClient restClient = RestClient.builder().requestFactory(this).build();

    public TestRestClient(ClientHttpResponse mockResponse) {
        this.mockResponse = mockResponse;
    }

    public TestRestClient(String mockResponseBody) {
        this.mockResponse = new MockClientHttpResponse(mockResponseBody.getBytes(StandardCharsets.UTF_8), HttpStatus.OK);
    }

    public RestClient getRestClient() {
        return restClient;
    }

    public String getQuery() {
        return query;
    }

    public String getRequestBody() {
        return lastRequest.getBodyAsString(StandardCharsets.UTF_8);
    }

    public HttpHeaders getRequestHeader() {
        return lastRequest.getHeaders();
    }

    @Override
    public ClientHttpRequest createRequest(URI uri, HttpMethod httpMethod) {
        this.query = uri.toString();
        lastRequest = new MockClientHttpRequest(httpMethod, uri);
        lastRequest.setResponse(mockResponse);
        return lastRequest;
    }
}
