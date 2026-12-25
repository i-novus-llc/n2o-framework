package net.n2oapp.framework.sandbox.service;

import net.n2oapp.framework.sandbox.templates.ProjectSearcher;
import net.n2oapp.framework.sandbox.templates.SearchProjectModel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

@SpringBootTest(
        classes = {ProjectSearcher.class},
        properties = {"n2o.sandbox.project-search-folders:/test_examples"})
public class ProjectSearcherTest {

    @Autowired
    private ProjectSearcher projectSearcher;

    @Test
    public void searchTest() throws IOException {
        // matches only in one project
        List<SearchProjectModel> result = projectSearcher.search("table", null);

        assertThat(result.size(), is(1));
        assertThat(result.get(0).getProjectId(), is("test_examples_case1"));
        List<SearchProjectModel.Item> items = result.get(0).getItems();
        assertThat(items.size(), is(2));
        assertThat(items.get(0).getFilename(), is("index.page.xml"));
        assertThat(items.get(0).getLine(), is("<table query-id=\"test\">"));
        assertThat(items.get(0).getLineNumber(), is(4));
        assertThat(items.get(1).getFilename(), is("index.page.xml"));
        assertThat(items.get(1).getLine(), is("</table>"));
        assertThat(items.get(1).getLineNumber(), is(9));


        // matches in several projects
        result = projectSearcher.search("test.json", null);

        assertThat(result.size(), is(2));
        assertThat(result.get(0).getProjectId(), is("test_examples_case1"));
        items = result.get(0).getItems();
        assertThat(items.size(), is(1));
        assertThat(items.get(0).getFilename(), is("test.query.xml"));
        assertThat(items.get(0).getLine(), is("<test file=\"test.json\"/>"));
        assertThat(items.get(0).getLineNumber(), is(4));

        assertThat(result.get(1).getProjectId(), is("test_examples_case2"));
        items = result.get(1).getItems();
        assertThat(items.size(), is(1));
        assertThat(items.get(0).getFilename(), is("test.query.xml"));
        assertThat(items.get(0).getLine(), is("<test file=\"test.json\"/>"));
        assertThat(items.get(0).getLineNumber(), is(4));

        // matches in none projects
        result = projectSearcher.search("abc", null);

        assertThat(result.size(), is(0));
    }

    @Test
    public void matchesInFilesWithDifferentExtensionsTest() throws IOException {
        List<SearchProjectModel> result = projectSearcher.search("form", null);

        assertThat(result.size(), is(2));
        assertThat(result.get(0).getProjectId(), is("test_examples_case1"));
        List<SearchProjectModel.Item> items = result.get(0).getItems();
        assertThat(items.size(), is(1));
        // properties file
        assertThat(items.get(0).getFilename(), is("application.properties"));
        assertThat(items.get(0).getLine(), is("n2o.api.widget.form.src=FormWidget"));
        assertThat(items.get(0).getLineNumber(), is(1));

        // xml files
        assertThat(result.get(1).getProjectId(), is("test_examples_case2"));
        assertThat(result.get(1).getItems().size(), is(4));
    }

    @Test
    public void searchJsonTest() throws IOException {
        List<SearchProjectModel> result = projectSearcher.search("test4", "json");

        assertThat(result.size(), is(2));
        for (SearchProjectModel project : result) {
            assertThat(project.getItems().size(), is(1));
            assertThat(project.getItems().get(0).getFilename(), is("test.json"));
        }
        assertThat(projectSearcher.search("test4", null).size(), is(2));
        assertThat(projectSearcher.search("test4", "xml").isEmpty(), is(true));
    }

    @Test
    public void projectMatchesLimitTest() throws IOException {
        List<SearchProjectModel> result = projectSearcher.search("id", null);

        // limit by 10
        assertThat(result.size(), is(2));
        assertThat(result.get(0).getProjectId(), is("test_examples_case1"));
        assertThat(result.get(0).getItems().size(), is(10));

        assertThat(result.get(1).getProjectId(), is("test_examples_case2"));
        assertThat(result.get(1).getItems().size(), is(10));
    }

}

