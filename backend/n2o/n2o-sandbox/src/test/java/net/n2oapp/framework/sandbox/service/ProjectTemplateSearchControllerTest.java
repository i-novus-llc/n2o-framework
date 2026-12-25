package net.n2oapp.framework.sandbox.service;

import net.n2oapp.framework.sandbox.templates.ProjectSearcher;
import net.n2oapp.framework.sandbox.templates.ProjectTemplateController;
import net.n2oapp.framework.sandbox.templates.SearchProjectModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProjectTemplateSearchControllerTest {
    private ProjectSearcher searcher;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        searcher = mock(ProjectSearcher.class);
        ProjectTemplateController controller = new ProjectTemplateController();
        ReflectionTestUtils.setField(controller, "projectSearcher", searcher);
        mvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void forwardsOptionalFilterAndPreservesResponse() throws Exception {
        when(searcher.search("button", "page.xml")).thenReturn(List.of(new SearchProjectModel("examples_case",
                List.of(new SearchProjectModel.Item("index.page.xml", "<button/>", 3)))));

        mvc.perform(get("/project/search").param("q", "button").param("fileType", "page.xml"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projectId").value("examples_case"))
                .andExpect(jsonPath("$[0].items[0].filename").value("index.page.xml"))
                .andExpect(jsonPath("$[0].items[0].line").value("<button/>"))
                .andExpect(jsonPath("$[0].items[0].lineNumber").value(3));
        verify(searcher).search("button", "page.xml");
    }

    @Test
    void acceptsMissingEmptyAndUnknownTypes() throws Exception {
        mvc.perform(get("/project/search").param("q", "needle"))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
        verify(searcher).search("needle", null);

        for (String type : List.of("", "missing", "*")) {
            mvc.perform(get("/project/search").param("q", "needle").param("fileType", type))
                    .andExpect(status().isOk()).andExpect(content().json("[]"));
            verify(searcher).search("needle", type);
        }
    }

    @Test
    void stillRequiresQuery() throws Exception {
        mvc.perform(get("/project/search").param("fileType", "page.xml"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(searcher);
    }
}
