package net.n2oapp.framework.sandbox.service;

import jakarta.servlet.http.HttpServletRequest;
import lombok.SneakyThrows;
import net.n2oapp.framework.api.exception.N2oException;
import net.n2oapp.framework.api.metadata.ReduxModelEnum;
import net.n2oapp.framework.api.metadata.meta.control.Text;
import net.n2oapp.framework.api.metadata.meta.page.Page;
import net.n2oapp.framework.api.metadata.meta.page.SimplePage;
import net.n2oapp.framework.api.metadata.meta.widget.form.Form;
import net.n2oapp.framework.boot.N2oEnvironmentConfiguration;
import net.n2oapp.framework.boot.N2oMetadataWebMvcConfiguration;
import net.n2oapp.framework.sandbox.file_storage.FileStorage;
import net.n2oapp.framework.sandbox.file_storage.model.FileModel;
import net.n2oapp.framework.sandbox.file_storage.model.ProjectFileName;
import net.n2oapp.framework.sandbox.resource.XsdSchemaParser;
import net.n2oapp.framework.sandbox.templates.FileCheckerController;
import net.n2oapp.framework.sandbox.templates.ProjectTemplateHolder;
import net.n2oapp.framework.sandbox.view.SandboxApplicationBuilderConfigurer;
import net.n2oapp.framework.sandbox.view.SandboxContext;
import net.n2oapp.framework.sandbox.view.SandboxPropertyResolver;
import net.n2oapp.framework.sandbox.view.ViewController;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.i18n.LocaleContext;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

/**
 * Тест на проверку обработки запросов на получение конфигурации и страницы примера
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        classes = {SandboxTestApplication.class, N2oEnvironmentConfiguration.class, N2oMetadataWebMvcConfiguration.class,
                ViewController.class, SandboxPropertyResolver.class, SandboxContext.class,
                XsdSchemaParser.class, SandboxApplicationBuilderConfigurer.class, ProjectTemplateHolder.class})
@PropertySource("classpath:sandbox.properties")
@EnableAutoConfiguration
class SandboxMetadataRetrievalTest {

    private static final String INDEX_XML = """
            <simple-page xmlns="http://n2oapp.net/framework/config/schema/page-4.0" name="Моя первая страница">
                <form>
                    <fields>
                        <text id="hello">Привет Мир!</text>
                    </fields>
                </form>
            </simple-page>
            """;

    @MockitoBean
    private HttpServletRequest request;

    @Autowired
    private ViewController viewController;

    @MockitoBean
    private FileStorage fileStorage;

    @Test
    void testConfigJsonOmitsNullUserProperties(@LocalServerPort int port) throws JSONException {
        doReturn(fileNames("index.page.xml")).when(fileStorage).getProjectFileNames("anonymous");
        doReturn(fileNames("index.page.xml", "user.properties")).when(fileStorage).getProjectFileNames("signedIn");
        doReturn("username=Joe\nroles=[USER,ADMIN]").when(fileStorage).getFileContent("signedIn", "user.properties");

        RestClient client = RestClient.create("http://localhost:" + port);
        JSONObject config = new JSONObject(client.get().uri("/view/anonymous/n2o/config").retrieve().body(String.class));
        assertThat(config.getJSONObject("user").length(), is(0));
        assertThat(config.getJSONObject("menu").getJSONObject("layout").getBoolean("fixed"), is(false));

        config = new JSONObject(client.get().uri("/view/signedIn/n2o/config").retrieve().body(String.class));
        JSONObject user = config.getJSONObject("user");
        assertThat(user.length(), is(2));
        assertThat(user.getString("username"), is("Joe"));
        assertThat(user.getJSONArray("roles").getString(0), is("USER"));
        assertThat(user.getJSONArray("roles").getString(1), is("ADMIN"));
    }

    @SneakyThrows
    @Test
    void testGetConfig() {
        doReturn(fileNames("index.page.xml", "config.json"))
                .when(fileStorage).getProjectFileNames("myProjectId");
        doReturn("{\"sandboxFixture\":{\"enabled\":true}}")
                .when(fileStorage).getFileContent("myProjectId", "config.json");
        JSONObject config = new JSONObject(viewController.getConfig("myProjectId"));

        assertThat(config.getString("project"), is("myProjectId"));
        assertThat(config.getJSONObject("sandboxFixture").getBoolean("enabled"), is(true));

        assertThat(config.getJSONObject("menu").getJSONObject("header").getString("extraMenu"), is("{}"));
        assertThat(config.getJSONObject("menu").getJSONObject("header").getString("menu"), is("{}"));
        assertThat(config.getJSONObject("menu").getJSONObject("header").getString("src"), is("Header"));
        assertThat(config.getJSONObject("menu").getJSONObject("header").getJSONObject("logo").getString("title"), is("N2O"));

        assertThat(config.getJSONObject("menu").getJSONObject("footer").getString("src"), is("DefaultFooter"));

        assertThat(config.getJSONObject("menu").getJSONObject("layout").getBoolean("fixed"), is(false));
        assertThat(config.getJSONObject("menu").getJSONObject("layout").getBoolean("fullSizeHeader"), is(true));

        assertThat(config.getJSONObject("user").getString("username"), is("null"));
        assertThat(config.getJSONObject("user").getString("permissions"), is("null"));
        assertThat(config.getJSONObject("user").getString("roles"), is("null"));
        verify(fileStorage, never()).getProjectFiles("myProjectId");
        verify(fileStorage).getProjectFileNames("myProjectId");
        verify(fileStorage).getFileContent("myProjectId", "config.json");
        verify(fileStorage, never()).getFileContent("myProjectId", "index.page.xml");
    }

    @Test
    void testGetConfigSkipsOptionalFilesMissingFromProjectRoot() throws JSONException {
        doReturn(List.of(
                new ProjectFileName("application.properties", "nested/application.properties"),
                new ProjectFileName("user.properties", "nested/user.properties"),
                new ProjectFileName("config.json", "nested/config.json")))
                .when(fileStorage).getProjectFileNames("myProjectId");

        JSONObject config = new JSONObject(viewController.getConfig("myProjectId"));

        assertThat(config.getJSONObject("menu").getJSONObject("header").getString("src"), is("Header"));
        assertThat(config.getJSONObject("user").getString("username"), is("null"));
        verify(fileStorage).getProjectFileNames("myProjectId");
        verify(fileStorage, never()).getFileContent(eq("myProjectId"), anyString());
    }

    private void mockProjectFiles() {
        doReturn(fileNames("index.page.xml", "unused.page.xml", "unused.json", "unused.js"))
                .when(fileStorage).getProjectFileNames("myProjectId");
        doReturn(INDEX_XML).when(fileStorage).getFileContent("myProjectId", "index.page.xml");
    }

    @Test
    void testGetPageLoadsOnlyRequiredFiles() {
        SimplePage page = (SimplePage) getIndexPage();

        verify(fileStorage, never()).getProjectFiles("myProjectId");
        verify(fileStorage).getProjectFileNames("myProjectId");
        verify(fileStorage).getFileContent("myProjectId", "index.page.xml");
        verify(fileStorage, never()).getFileContent("myProjectId", "application.properties");
        verify(fileStorage, never()).getFileContent("myProjectId", "unused.page.xml");
        verify(fileStorage, never()).getFileContent("myProjectId", "unused.json");
        verify(fileStorage, never()).getFileContent("myProjectId", "unused.js");

        testGetPageMetadataAndRoutes(page);
        testGetPageForm(page);
    }

    private void testGetPageMetadataAndRoutes(SimplePage page) {
        assertThat(page.getId(), is("_"));
        assertThat(page.getModels().size(), is(0));
        assertThat(page.getSrc(), is("SimplePage"));
        assertThat(page.getBreadcrumb().getFirst().getLabel(), is("Моя первая страница"));
        assertThat(page.getPageProperty().getHtmlTitle(), is("Моя первая страница"));
        assertThat(page.getRoutes().getQueryMapping().size(), is(0));
        assertThat(page.getRoutes().getSet().iterator().next(), is("/"));

        var datasource = page.getDatasources().get("_w1");

        assertThat(datasource.getDependencies().size(), is(0));
        assertThat(datasource.getId(), is("_w1"));
        assertThat(datasource.getPaging().getSize(), is(1));
        assertThat(datasource.getValidations(ReduxModelEnum.RESOLVE).size(), is(0));
    }

    private void testGetPageForm(SimplePage page) {
        Form form = (Form) page.getWidget();

        assertThat(form.getId(), is("_w1"));
        assertThat(form.getDatasource(), is("_w1"));
        assertThat(form.getSrc(), is("FormWidget"));
        assertThat(form.getComponent().getAutoFocus(), is(false));
        assertThat(form.getComponent().getModelPrefix(), is("resolve"));
        assertThat(form.getComponent().getPrompt(), is(false));
        assertThat(form.getComponent().getFieldsets().getFirst().getSrc(), is("StandardFieldset"));

        var fieldset = form.getComponent().getFieldsets().getFirst();
        Text field = (Text) fieldset.getRows().getFirst().getCols().getFirst().getFields().getFirst();

        assertThat(field.getId(), is("hello"));
        assertThat(field.getDependencies().size(), is(0));
        assertThat(field.getEnabled(), is(true));
        assertThat(field.getNoLabelBlock(), is(false));
        assertThat(field.getRequired(), is(false));
        assertThat(field.getSrc(), is("TextField"));
        assertThat(field.getVisible(), is(true));
        assertThat(field.getContent(), is("Привет Мир!"));
    }

    @Test
    void testNextRequestReadsUpdatedMetadata() {
        doReturn("/n2o/page/").when(request).getRequestURI();
        doReturn(fileNames("index.page.xml"), fileNames("index.page.xml", "messages_ru.properties"))
                .when(fileStorage).getProjectFileNames("myProjectId");
        doReturn(INDEX_XML, INDEX_XML.replace("Моя первая страница", "Обновлённая страница"))
                .when(fileStorage).getFileContent("myProjectId", "index.page.xml");

        assertThat(viewController.getPage("myProjectId", request).getBreadcrumb().getFirst().getLabel(), is("Моя первая страница"));
        assertThat(viewController.getPage("myProjectId", request).getBreadcrumb().getFirst().getLabel(), is("Обновлённая страница"));
        verify(fileStorage, times(2)).getProjectFileNames("myProjectId");
        verify(fileStorage, times(2)).getFileContent("myProjectId", "index.page.xml");
        verify(fileStorage, never()).getFileContent("myProjectId", "messages_ru.properties");
    }

    @Test
    void testPageLoadsOnlyTheFirstAccessSchema() {
        doReturn("/n2o/page/").when(request).getRequestURI();
        doReturn(fileNames("index.page.xml", "first.access.xml", "second.access.xml"))
                .when(fileStorage).getProjectFileNames("myProjectId");
        doReturn(INDEX_XML).when(fileStorage).getFileContent("myProjectId", "index.page.xml");
        doReturn("""
                <access xmlns="http://n2oapp.net/framework/config/schema/access-2.0">
                    <permit-all>
                        <page-access page-id="index"/>
                    </permit-all>
                </access>
                """).when(fileStorage).getFileContent("myProjectId", "first.access.xml");

        assertThat(viewController.getPage("myProjectId", request).getSrc(), is("SimplePage"));
        verify(fileStorage).getFileContent("myProjectId", "first.access.xml");
        verify(fileStorage, never()).getFileContent("myProjectId", "second.access.xml");
    }

    @Test
    void testPageUsesStoragePathAndPrefersRootFileWithSameName() {
        doReturn("/n2o/page/").when(request).getRequestURI();
        ProjectFileName nestedIndex = new ProjectFileName("index.page.xml", "nested/index.page.xml");
        doReturn(List.of(nestedIndex), List.of(new ProjectFileName("index.page.xml"), nestedIndex))
                .when(fileStorage).getProjectFileNames("myProjectId");
        doReturn(INDEX_XML).when(fileStorage).getFileContent("myProjectId", "nested/index.page.xml");
        doReturn(INDEX_XML.replace("Моя первая страница", "Страница из корня"))
                .when(fileStorage).getFileContent("myProjectId", "index.page.xml");

        assertThat(viewController.getPage("myProjectId", request).getBreadcrumb().getFirst().getLabel(), is("Моя первая страница"));
        assertThat(viewController.getPage("myProjectId", request).getBreadcrumb().getFirst().getLabel(), is("Страница из корня"));
        verify(fileStorage).getFileContent("myProjectId", "nested/index.page.xml");
        verify(fileStorage).getFileContent("myProjectId", "index.page.xml");
    }

    @Test
    void testReportsMissingMetadataFile() {
        doReturn("/n2o/page/").when(request).getRequestURI();
        doReturn(List.of(new ProjectFileName("index.page.xml", "nested/index.page.xml")))
                .when(fileStorage).getProjectFileNames("myProjectId");

        N2oException error = assertThrows(N2oException.class, () -> viewController.getPage("myProjectId", request));

        assertThat(error.getMessage(), containsString("nested/index.page.xml"));
        verify(fileStorage).getFileContent("myProjectId", "nested/index.page.xml");
    }

    @Test
    void testTemplatePageUsesClasspath() {
        String projectId = "examples_hello_world";
        doReturn("/n2o/page/").when(request).getRequestURI();

        assertThat(viewController.getPage(projectId, request).getSrc(), is("SimplePage"));
        verify(fileStorage, never()).getProjectFileNames(projectId);
        verify(fileStorage, never()).getProjectFiles(projectId);
        verify(fileStorage, never()).getFileContent(projectId, "index.page.xml");
    }

    @Test
    void testCheckFilesReadsXmlFromRequest() {
        LocaleContext previousLocale = LocaleContextHolder.getLocaleContext();
        try {
            var response = new FileCheckerController().checkFiles(List.of(new FileModel()
                    .setFile("index.page.xml")
                    .setSource(INDEX_XML)));
            assertThat(response.getBody().isSuccess(), is(true));
        } finally {
            LocaleContextHolder.setLocaleContext(previousLocale);
        }
    }

    private Page getIndexPage() {
        mockProjectFiles();
        doReturn("/n2o/page/").when(request).getRequestURI();
        return viewController.getPage("myProjectId", request);
    }

    private static List<ProjectFileName> fileNames(String... names) {
        return Arrays.stream(names).map(ProjectFileName::new).toList();
    }
}
