package net.n2oapp.framework.sandbox.service;

import net.n2oapp.framework.sandbox.templates.ProjectSearcher;
import net.n2oapp.framework.sandbox.templates.SearchProjectModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProjectSearcherFileTypeTest {
    private ProjectSearcher searcher;
    private ResourcePatternResolver loader;

    @BeforeEach
    void setUp() {
        searcher = new ProjectSearcher();
        loader = mock(ResourcePatternResolver.class);
        ReflectionTestUtils.setField(searcher, "resourceLoader", loader);
        ReflectionTestUtils.setField(searcher, "projectFolders", List.of("/examples"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"page.xml", "query.xml", "object.xml", "widget.xml", "fieldset.xml", "application.xml",
            "access.xml", "menu.xml", "sidebar.xml", "xml", "json", "js", "html", "properties"})
    void filtersByCaseSensitiveDottedSuffix(String type) throws IOException {
        resources(
                resource("case", "demo." + type, "  NEEDLE  \nneedle"),
                resource("case", "demo." + type.toUpperCase(), "needle"),
                resource("case", type, "needle"),
                resource("case", "demo." + type + ".bak", "needle"),
                resource("case", "demo.other", "needle"));

        List<SearchProjectModel> result = searcher.search("needle", type);

        assertEquals(1, result.size());
        assertEquals("examples_case", result.get(0).getProjectId());
        List<SearchProjectModel.Item> items = result.get(0).getItems();
        assertEquals(2, items.size());
        assertEquals("demo." + type, items.get(0).getFilename());
        assertEquals("NEEDLE", items.get(0).getLine());
        assertEquals(1, items.get(0).getLineNumber());
        assertEquals(2, items.get(1).getLineNumber());
    }

    @Test
    void emptyOrAbsentFilterPreservesAllSearchableFiles() throws IOException {
        Resource unreadable = mock(Resource.class);
        resources(resource("case", "demo.page.xml", "needle"),
                resource("case", "application.properties", "needle"),
                resource("case", "test.json", "needle"), unreadable);

        for (String type : new String[]{null, ""}) {
            List<SearchProjectModel> result = searcher.search("needle", type);
            assertEquals(1, result.size());
            assertEquals(List.of("demo.page.xml", "application.properties", "test.json"), filenames(result));
        }
        verify(unreadable, never()).getInputStream();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "json")
    void skipsOnlyAiMetadataBeforeReadingFiles(String type) throws IOException {
        Resource metadata = spy(resource("case", "_ai.json", "needle"));
        resources(metadata, resource("case", "test.json", "needle"),
                resource("case", "demo_ai.json", "needle"));

        assertEquals(List.of("test.json", "demo_ai.json"), filenames(searcher.search("needle", type)));
        verify(metadata, never()).getInputStream();
    }

    @Test
    void xmlIncludesBothSimpleAndCompoundExtensions() throws IOException {
        resources(resource("case", "demo.xml", "needle"),
                resource("case", "demo.page.xml", "needle"),
                resource("case", "demo.query.xml", "needle"),
                resource("case", "demo.json", "needle"));

        assertEquals(List.of("demo.xml", "demo.page.xml", "demo.query.xml"), filenames(searcher.search("needle", "xml")));
        assertEquals(List.of("demo.page.xml"), filenames(searcher.search("needle", "page.xml")));
    }

    @Test
    void treatsUnknownTypeLiterallyWithoutValidationOrXmlParsing() throws IOException {
        resources(resource("case", "demo.p.ge.xml", "needle"),
                resource("case", "demo.page.xml", "needle"),
                resource("case", "demo.custom.xml", "not XML: needle"));

        assertEquals(List.of("demo.p.ge.xml"), filenames(searcher.search("needle", "p.ge.xml")));
        assertEquals(List.of("demo.custom.xml"), filenames(searcher.search("needle", "custom.xml")));
        for (String type : List.of("missing", "*", "page|custom.xml", "../page.xml", " page.xml ", "PAGE.XML"))
            assertTrue(searcher.search("needle", type).isEmpty());
    }

    @Test
    void filtersBeforeReadingFilesAndCountingProjectMatches() throws IOException {
        Resource otherType = spy(resource("case", "demo.query.xml", "needle\n".repeat(15)));
        resources(otherType, resource("case", "demo.page.xml", "needle\n".repeat(15)),
                resource("empty", "empty.page.xml", "no matches"));

        List<SearchProjectModel> result = searcher.search("needle", "page.xml");

        assertEquals(1, result.size());
        assertEquals(10, result.get(0).getItems().size());
        assertTrue(result.get(0).getItems().stream().allMatch(item -> item.getFilename().equals("demo.page.xml")));
        verify(otherType, never()).getInputStream();
    }

    @Test
    void otherTypesDoNotConsumeProjectLimit() throws IOException {
        List<Resource> resources = new ArrayList<>();
        for (int i = 0; i < 31; i++)
            resources.add(resource("query" + i, "demo.query.xml", "needle"));
        for (int i = 0; i < 31; i++)
            resources.add(resource("page" + i, "demo.page.xml", "needle"));
        resources(resources.toArray(Resource[]::new));

        List<SearchProjectModel> result = searcher.search("needle", "page.xml");

        assertEquals(30, result.size());
        assertTrue(result.stream().allMatch(project -> project.getProjectId().startsWith("examples_page")));
        assertEquals(30, searcher.search("needle", null).size());
    }

    private void resources(Resource... resources) throws IOException {
        when(loader.getResources("classpath*:/examples/**")).thenReturn(resources);
    }

    private Resource resource(String project, String filename, String text) {
        return new ByteArrayResource(text.getBytes(StandardCharsets.UTF_8)) {
            @Override
            public String getFilename() {
                return filename;
            }

            @Override
            public URL getURL() throws IOException {
                return new URL("file:/examples/" + project + "/" + filename);
            }
        };
    }

    private List<String> filenames(List<SearchProjectModel> result) {
        return result.stream().flatMap(project -> project.getItems().stream())
                .map(SearchProjectModel.Item::getFilename).toList();
    }
}
