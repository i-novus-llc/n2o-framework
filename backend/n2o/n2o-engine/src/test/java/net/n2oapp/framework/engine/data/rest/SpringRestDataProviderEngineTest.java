package net.n2oapp.framework.engine.data.rest;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import net.n2oapp.criteria.dataset.DataSet;
import net.n2oapp.framework.api.data.DomainProcessor;
import net.n2oapp.framework.api.data.exception.N2oQueryExecutionException;
import net.n2oapp.framework.api.metadata.dataprovider.N2oRestDataProvider;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.http.client.MockClientHttpResponse;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

class SpringRestDataProviderEngineTest {

    private static final ObjectMapper objectMapper = dataObjectMapper();
    
    @Test
    void testSimple() {
        TestRestClient restClient = new TestRestClient("");
        SpringRestDataProviderEngine actionEngine = new SpringRestDataProviderEngine(restClient.getRestClient(), objectMapper);
        N2oRestDataProvider dataProvider = new N2oRestDataProvider();
        dataProvider.setQuery("http://www.example.org/{id}");
        dataProvider.setMethod(N2oRestDataProvider.MethodEnum.POST);
        Map<String, Object> request = new HashMap<>();
        request.put("id", 1);
        actionEngine.invoke(dataProvider, request);
        HttpHeaders header = restClient.getRequestHeader();
        assertEquals(MediaType.APPLICATION_JSON, header.getContentType());
        assertEquals(List.of(MediaType.APPLICATION_JSON, new MediaType("application", "*+json")), header.getAccept());
        assertThat(restClient.getQuery(), is("http://www.example.org/1"));

        //случай с повторением параметра
        restClient = new TestRestClient("");
        actionEngine = new SpringRestDataProviderEngine(restClient.getRestClient(), objectMapper);
        dataProvider = new N2oRestDataProvider();
        dataProvider.setQuery("http://www.example.org/{id}/{id}");
        dataProvider.setMethod(N2oRestDataProvider.MethodEnum.POST);
        actionEngine.invoke(dataProvider, request);
        assertThat(restClient.getQuery(), is("http://www.example.org/1/1"));
    }

    @Test
    void testAcceptHeaderPrecedence() {
        TestRestClient transport = new TestRestClient("1");
        String configuredAccept = "application/vnd.example+json";
        RestClient restClient = transport.getRestClient().mutate()
                .defaultHeader(HttpHeaders.ACCEPT, configuredAccept)
                .build();
        SpringRestDataProviderEngine engine = new SpringRestDataProviderEngine(restClient, objectMapper);
        N2oRestDataProvider invocation = new N2oRestDataProvider();
        invocation.setQuery("http://www.example.org/");

        engine.invoke(invocation, Map.of());
        assertEquals(List.of(configuredAccept), transport.getRequestHeader().get(HttpHeaders.ACCEPT));

        String forwardedAccept = "application/problem+json";
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HttpHeaders.ACCEPT, forwardedAccept);
        invocation.setForwardedHeaders("accept");
        var previousRequestAttributes = RequestContextHolder.getRequestAttributes();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        try {
            engine.invoke(invocation, Map.of());
            assertEquals(List.of(forwardedAccept), transport.getRequestHeader().get(HttpHeaders.ACCEPT));
        } finally {
            RequestContextHolder.setRequestAttributes(previousRequestAttributes);
        }
    }

    @Test
    void testFails() {
        TestRestClient restClient = new TestRestClient(new MockClientHttpResponse("Error".getBytes(StandardCharsets.UTF_8), HttpStatus.INTERNAL_SERVER_ERROR));
        SpringRestDataProviderEngine actionEngine = new SpringRestDataProviderEngine(restClient.getRestClient(), objectMapper);
        N2oRestDataProvider invocation = new N2oRestDataProvider();
        invocation.setQuery("http://www.example.org/");
        invocation.setMethod(N2oRestDataProvider.MethodEnum.GET);
        Map<String, Object> request = new HashMap<>();

        try {
            actionEngine.invoke(invocation, request);
            fail();
        } catch (N2oQueryExecutionException e) {
            HttpStatusCodeException cause = (HttpStatusCodeException) e.getCause();
            assertThat(cause.getStatusCode(), is(HttpStatus.INTERNAL_SERVER_ERROR));
            assertThat(cause.getResponseBodyAsString(), is("Error"));
        }
    }

    /**
     * Проверка проброса заголовков клиента
     */
    @Test
    void testHeadersAndCookiesForwarding() {
        TestRestClient restClient = new TestRestClient("1");
        SpringRestDataProviderEngine actionEngine = new SpringRestDataProviderEngine(restClient.getRestClient(), objectMapper);
        N2oRestDataProvider invocation = new N2oRestDataProvider();
        invocation.setQuery("http://www.example.org/");
        invocation.setForwardedHeaders("testForwardedHeader");
        invocation.setForwardedCookies("c1,c3");
        invocation.setMethod(N2oRestDataProvider.MethodEnum.GET);
        Map<String, Object> request = new HashMap<>();

        HttpServletRequest httpServletRequest = new MockHttpServletRequest() {
            @Override
            public String getHeader(String name) {
                if ("testForwardedHeader".equals(name))
                    return "ForwardedHeaderValue";
                if ("testNotForwardHeader".equals(name))
                    return "testNotForwardHeaderValue";
                return null;
            }

            @Override
            public Enumeration<String> getHeaderNames() {
                return Collections.enumeration(List.of("testForwardedHeader", "testNotForwardHeader"));
            }

            @Override
            public Cookie[] getCookies() {
                return new Cookie[]{new Cookie("c1", "c1Value"), new Cookie("c2", "c2Value"), new Cookie("c3", "c3Value")};
            }
        };

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(httpServletRequest));
        actionEngine.invoke(invocation, request);
        assertEquals("ForwardedHeaderValue", (restClient.getRequestHeader()).get("testForwardedHeader").get(0));
        assertEquals("c3=c3Value;c1=c1Value", (restClient.getRequestHeader()).get("cookie").get(0));
        assertEquals(Boolean.FALSE, (restClient.getRequestHeader()).containsHeader("testNotForwardHeader"));

        invocation.setForwardedCookies("*");
        invocation.setForwardedHeaders("*");

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(httpServletRequest));
        actionEngine.invoke(invocation, request);
        assertEquals("ForwardedHeaderValue", (restClient.getRequestHeader()).get("testForwardedHeader").get(0));
        assertEquals("c1=c1Value;c2=c2Value;c3=c3Value", (restClient.getRequestHeader()).get("cookie").get(0));
        assertEquals("testNotForwardHeaderValue", (restClient.getRequestHeader()).get("testNotForwardHeader").get(0));

        httpServletRequest = new MockHttpServletRequest() {
            @Override
            public String getHeader(String name) {
                if ("testHeaderFromProperty1".equals(name))
                    return "testHeaderFromProperty1Value";
                return null;
            }

            @Override
            public Cookie[] getCookies() {
                return new Cookie[]{new Cookie("cfp1", "cfp1Value")};
            }
        };
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(httpServletRequest));
        invocation.setForwardedHeaders(null);
        actionEngine.setForwardHeaders("testHeaderFromProperty1");
        invocation.setForwardedCookies(null);
        actionEngine.setForwardCookies("cfp1");
        actionEngine.invoke(invocation, request);
        assertEquals("testHeaderFromProperty1Value", (restClient.getRequestHeader()).get("testHeaderFromProperty1").get(0));
        assertEquals("cfp1=cfp1Value", (restClient.getRequestHeader()).get("cookie").get(0));
        assertEquals(Boolean.FALSE, (restClient.getRequestHeader()).containsHeader("testNotForwardHeader"));
    }

    @Test
    void testResponse() throws UnsupportedEncodingException {
        //response integer
        TestRestClient restClient = new TestRestClient("1");
        SpringRestDataProviderEngine actionEngine = new SpringRestDataProviderEngine(restClient.getRestClient(), objectMapper);
        N2oRestDataProvider invocation = new N2oRestDataProvider();
        invocation.setQuery("http://www.example.org/");
        invocation.setMethod(N2oRestDataProvider.MethodEnum.GET);
        Map<String, Object> request = new HashMap<>();

        Object result = actionEngine.invoke(invocation, request);
        assertThat(result, is(1));
        assertEquals(List.of(MediaType.APPLICATION_JSON, new MediaType("application", "*+json")),
                restClient.getRequestHeader().getAccept());

        //response map
        restClient = new TestRestClient("{\"id\" : \"1\"}");
        actionEngine = new SpringRestDataProviderEngine(restClient.getRestClient(), objectMapper);
        invocation = new N2oRestDataProvider();
        invocation.setQuery("http://www.example.org/");
        invocation.setMethod(N2oRestDataProvider.MethodEnum.GET);
        request = new HashMap<>();

        result = actionEngine.invoke(invocation, request);
        assertThat(result, instanceOf(DataSet.class));
        assertThat(((DataSet) result).get("id"), is("1"));

        //response list
        restClient = new TestRestClient("[{\"id\" : \"1\"}]");
        actionEngine = new SpringRestDataProviderEngine(restClient.getRestClient(), objectMapper);
        invocation = new N2oRestDataProvider();
        invocation.setQuery("http://www.example.org/");
        invocation.setMethod(N2oRestDataProvider.MethodEnum.GET);
        request = new HashMap<>();

        result = actionEngine.invoke(invocation, request);
        assertThat(result, instanceOf(List.class));
        assertThat(((List) result).get(0), instanceOf(DataSet.class));
        assertThat(((DataSet) ((List) result).get(0)).get("id"), is("1"));

        //response empty
        restClient = new TestRestClient("");
        actionEngine = new SpringRestDataProviderEngine(restClient.getRestClient(), objectMapper);
        invocation = new N2oRestDataProvider();
        invocation.setQuery("http://www.example.org/");
        invocation.setMethod(N2oRestDataProvider.MethodEnum.GET);
        request = new HashMap<>();

        result = actionEngine.invoke(invocation, request);
        assertThat(result, nullValue());
    }

    @Test
    void testReplacePlaceholders() throws JsonProcessingException {
        TestRestClient restClient = new TestRestClient("");
        SpringRestDataProviderEngine actionEngine = new SpringRestDataProviderEngine(restClient.getRestClient(), objectMapper);
        N2oRestDataProvider dataProvider = new N2oRestDataProvider();
        dataProvider.setMethod(N2oRestDataProvider.MethodEnum.POST);
//        dataProvider.setFiltersSeparator("&");//by default
        dataProvider.setJoinSeparator(";");
        dataProvider.setSelectSeparator(";");
        dataProvider.setSortingSeparator("&");
        dataProvider.setQuery("http://www.example.org/findAll;{select};{join}?{filters}&amp;{sorting}&amp;offset={offset}&amp;limit={limit}&amp;count={count}&amp;page={page}");

        Map<String, Object> request = new HashMap<>();
        request.put("select", Arrays.asList("id", "name"));
        request.put("join", Arrays.asList("join=table2", "join=table3"));
        request.put("filters", Arrays.asList("id={id}", "name={name}"));
        request.put("sorting", Arrays.asList("sort=id,{idSortDir}", "sort=name,{nameSortDir}"));
        request.put("limit", 1);
        request.put("offset", 2);
        request.put("count", 3);
        request.put("id", 123);
        request.put("name", "test");
        request.put("idSortDir", "ASC");
        request.put("nameSortDir", "DESC");
        request.put("page", 1);
        actionEngine.invoke(dataProvider, request);
        assertThat(restClient.getQuery(), is("http://www.example.org/findAll;id;name;join=table2;join=table3?id=123&name=test&sort=id,ASC&sort=name,DESC&offset=2&limit=1&count=3&page=1"));
        Map<String, Object> body = objectMapper.readValue(restClient.getRequestBody(), Map.class);
        assertThat(body.get("id"), is("123"));
        assertThat(body.get("name"), is("test"));

        restClient = new TestRestClient("");
        actionEngine = new SpringRestDataProviderEngine(restClient.getRestClient(), objectMapper);
        dataProvider = new N2oRestDataProvider();
        dataProvider.setMethod(N2oRestDataProvider.MethodEnum.POST);
        dataProvider.setQuery("http://www.example.org/findAll?{filters}");
        dataProvider.setFiltersSeparator("&");
        request = new HashMap<>();
        request.put("select", Arrays.asList("id", "name"));
        request.put("join", Arrays.asList("join=table2", "join=table3"));
        request.put("filters", Arrays.asList("id={id}", "name={name}"));
        request.put("sorting", Arrays.asList("sort=id,{idSortDir}", "sort=name,{nameSortDir}"));
        request.put("limit", 1);
        request.put("offset", 2);
        request.put("count", 3);
        request.put("id", 123);
        request.put("name", "test");
        request.put("idSortDir", "ASC");
        request.put("nameSortDir", "DESC");
        request.put("page", 1);

        actionEngine.invoke(dataProvider, request);
        assertThat(restClient.getQuery(), is("http://www.example.org/findAll?id=123&name=test"));

        body = objectMapper.readValue(restClient.getRequestBody(), Map.class);
        assertThat(body.get("offset"), is(2));
        assertThat(body.get("idSortDir"), is("ASC"));
        assertThat(body.get("limit"), is(1));
        assertThat(body.get("count"), is(3));
        assertThat(body.get("name"), is("test"));
        assertThat(body.get("nameSortDir"), is("DESC"));
        assertThat(body.get("id"), is("123"));
        assertThat(body.get("page"), is(1));
    }

    @Test
    void testBaseUrl() {
        DataSet res = new DataSet();
        res.put("id", 1);
        res.put("name", "test");
        TestRestClient restClient = new TestRestClient("");
        SpringRestDataProviderEngine actionEngine = new SpringRestDataProviderEngine(restClient.getRestClient(), objectMapper);
        actionEngine.setBaseRestUrl("http://localhost:8080");
        N2oRestDataProvider dataProvider = new N2oRestDataProvider();
        dataProvider.setMethod(N2oRestDataProvider.MethodEnum.POST);
        dataProvider.setQuery("/findAll");
        Map<String, Object> request = new HashMap<>();
        actionEngine.invoke(dataProvider, request);
        assertThat(restClient.getQuery(), is("http://localhost:8080/findAll"));

        //случай без / в url
        restClient = new TestRestClient("");
        actionEngine = new SpringRestDataProviderEngine(restClient.getRestClient(), objectMapper);
        dataProvider = new N2oRestDataProvider();
        actionEngine.setBaseRestUrl("http://localhost:8080");
        dataProvider.setMethod(N2oRestDataProvider.MethodEnum.POST);
        dataProvider.setQuery("findAll");
        request = new HashMap<>();
        actionEngine.invoke(dataProvider, request);
        assertThat(restClient.getQuery(), is("http://localhost:8080/findAll"));
    }

    @Test
    void testNoMethodSet() {
        DataSet req = new DataSet();
        req.put("id", 1);
        req.put("name", "test");
        TestRestClient restClient = new TestRestClient("");
        SpringRestDataProviderEngine actionEngine = new SpringRestDataProviderEngine(restClient.getRestClient(), objectMapper);
        N2oRestDataProvider dataProvider = new N2oRestDataProvider();
        dataProvider.setQuery("http://www.example.org/{id}");

        Map<String, Object> request = new HashMap<>();
        request.put("id", 1);
        actionEngine.invoke(dataProvider, request);
        assertThat(restClient.getQuery(), is("http://www.example.org/1"));
    }

    @Test
    void testDateSerializing() {
        TestRestClient restClient = new TestRestClient("");
        SpringRestDataProviderEngine actionEngine = new SpringRestDataProviderEngine(restClient.getRestClient(), objectMapper);
        actionEngine.setBaseRestUrl("http://localhost:8080");
        N2oRestDataProvider dataProvider = new N2oRestDataProvider();
        dataProvider.setQuery("test/path?{filters}");
        dataProvider.setFiltersSeparator("&");

        Map<String, Object> request = new HashMap<>();

        request.put("date.begin", new Date(0));
        request.put("filters", Collections.singletonList("date={date.begin}"));
        actionEngine.invoke(dataProvider, request);
        assertThat(restClient.getQuery(), is("http://localhost:8080/test/path?date=1970-01-01T00:00:00"));
    }

    @Test
    void testDateDeserializing() {
        TestRestClient restClient = new TestRestClient("{\"date_begin\":\"17.11.2018\"}");
        SpringRestDataProviderEngine actionEngine = new SpringRestDataProviderEngine(restClient.getRestClient(), objectMapper);
        actionEngine.setBaseRestUrl("http://localhost:8080");
        N2oRestDataProvider dataProvider = new N2oRestDataProvider();
        dataProvider.setQuery("/test");
        Map<String, Object> request = new HashMap<>();

        DataSet result = (DataSet) actionEngine.invoke(dataProvider, request);
        assertThat(result.get("date_begin"), is("17.11.2018"));

        restClient = new TestRestClient("{\"date_time_begin\":\"2018-11-17T23:59:59\"}");
        actionEngine = new SpringRestDataProviderEngine(restClient.getRestClient(), objectMapper);
        result = (DataSet) actionEngine.invoke(dataProvider, request);
        assertThat(result.get("date_time_begin"), is("2018-11-17T23:59:59"));
    }

    @Test
    void testListParameters() {
        TestRestClient restClient = new TestRestClient("");
        SpringRestDataProviderEngine actionEngine = new SpringRestDataProviderEngine(restClient.getRestClient(), objectMapper);
        N2oRestDataProvider dataProvider = new N2oRestDataProvider();
        dataProvider.setFiltersSeparator("&");
        dataProvider.setQuery("http://www.example.org/path?{filters}");
        dataProvider.setMethod(N2oRestDataProvider.MethodEnum.GET);
        Map<String, Object> request = new HashMap<>();
        request.put("filters", new ArrayList<>());
        request.put("filter1*.id", Arrays.asList("1", "2", null));
        request.put("filter2*.name", Arrays.asList("a", "b"));
        request.put("filter3*.value", "testValue");
        ((List) request.get("filters")).add("filter1={filter1*.id}");
        ((List) request.get("filters")).add("filter2={filter2*.name}");
        ((List) request.get("filters")).add("filter3={filter3*.value}");

        actionEngine.invoke(dataProvider, request);

        assertThat(restClient.getQuery(), is("http://www.example.org/path?filter1=1&filter1=2&filter2=a&filter2=b&filter3=testValue"));
    }

    @Test
    void testEncoding() {
        TestRestClient restClient = new TestRestClient("");
        SpringRestDataProviderEngine actionEngine = new SpringRestDataProviderEngine(restClient.getRestClient(), objectMapper);
        actionEngine.setBaseRestUrl("http://localhost:8080");
        N2oRestDataProvider dataProvider = new N2oRestDataProvider();
        dataProvider.setQuery("test/path?{filters}");
        dataProvider.setFiltersSeparator("&");

        Map<String, Object> request = new HashMap<>();
        request.put("space", " ");
        request.put("cyrillic", "ы");
        request.put("quote", "\"");
        request.put("param", "{abc}");
        request.put("nullParam", null);
        request.put("filters", Arrays.asList("f1={space}", "f2={cyrillic}", "f3={quote}", "f4={param}", "f5={nullParam}"));

        actionEngine.invoke(dataProvider, request);
        assertThat(restClient.getQuery(), is("http://localhost:8080/test/path?f1=%20&f2=%D1%8B&f3=%22&f4=%7Babc%7D"));
    }

    @Test
    void testUntrimmedUrl() {
        TestRestClient restClient = new TestRestClient("");
        SpringRestDataProviderEngine actionEngine = new SpringRestDataProviderEngine(restClient.getRestClient(), objectMapper);

        N2oRestDataProvider dataProvider = new N2oRestDataProvider();
        dataProvider.setQuery("\n" + "            http://www.example.org\n" + "        ");

        actionEngine.invoke(dataProvider, new HashMap<>());
        assertThat(restClient.getQuery(), is("http://www.example.org"));
    }

    private static ObjectMapper dataObjectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.setDateFormat(new SimpleDateFormat(DomainProcessor.JAVA_DATE_FORMAT));
        objectMapper.getDateFormat().setTimeZone(TimeZone.getTimeZone("UTC"));
        objectMapper.registerModule(new JavaTimeModule());
        return objectMapper;
    }
}
