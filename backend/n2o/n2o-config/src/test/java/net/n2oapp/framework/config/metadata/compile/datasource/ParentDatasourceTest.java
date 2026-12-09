package net.n2oapp.framework.config.metadata.compile.datasource;

import net.n2oapp.framework.api.exception.N2oException;
import net.n2oapp.framework.api.metadata.datasource.AbstractDatasource;
import net.n2oapp.framework.api.metadata.datasource.BrowserStorageDatasource;
import net.n2oapp.framework.api.metadata.datasource.InheritedDatasource;
import net.n2oapp.framework.api.metadata.datasource.StandardDatasource;
import net.n2oapp.framework.api.metadata.meta.action.copy.CopyAction;
import net.n2oapp.framework.api.metadata.meta.action.editlist.EditListAction;
import net.n2oapp.framework.api.metadata.meta.action.multi.MultiAction;
import net.n2oapp.framework.api.metadata.meta.action.refresh.RefreshAction;
import net.n2oapp.framework.api.metadata.meta.action.refresh.RefreshPayload;
import net.n2oapp.framework.api.metadata.meta.widget.form.Form;
import net.n2oapp.framework.api.metadata.meta.page.Page;
import net.n2oapp.framework.api.metadata.meta.page.StandardPage;
import net.n2oapp.framework.api.metadata.meta.widget.table.Table;
import net.n2oapp.framework.config.N2oApplicationBuilder;
import net.n2oapp.framework.config.metadata.compile.context.PageContext;
import net.n2oapp.framework.config.metadata.pack.*;
import net.n2oapp.framework.config.test.SourceCompileTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Тестирование источника данных родительской страницы
 */
class ParentDatasourceTest extends SourceCompileTestBase {

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
    }

    @Override
    protected void configure(N2oApplicationBuilder builder) {
        super.configure(builder);
        builder.packs(new N2oPagesPack(), new N2oRegionsPack(), new N2oWidgetsPack(), new N2oActionsPack(),
                new N2oCellsPack(), new N2oControlsPack(), new N2oFieldSetsPack());
    }

    @Test
    void testCopyActionBackwardCompatibility() {
        PageContext pageContext = new PageContext("testCopyActionFromParent", "/p");
        pageContext.setParentDatasourceIdsMap(Map.of("ds", "p_ds", "ds2", "p_ds2", "ds3", "p_ds3"));
        compile("net/n2oapp/framework/config/metadata/compile/datasource/parent/testCopyActionFromParent.page.xml",
                "net/n2oapp/framework/config/metadata/compile/datasource/parent/testCopyActionFromParentModal.page.xml")
                .get(pageContext);

        StandardPage page = (StandardPage) routeAndGet("/p/modal1/", Page.class);
        CopyAction submit = (CopyAction) page.getToolbar().getButton("submit").getAction();
        assertThat(submit.getPayload().getSource().getKey(), is("p_modal1_ds2"));
        assertThat(submit.getPayload().getTarget().getKey(), is("p_ds3"));

        Map<String, AbstractDatasource> datasources = page.getDatasources();
        assertThat(datasources.size(), is(2));
        assertThat(datasources.get("p_modal1_w1"), instanceOf(StandardDatasource.class));
        assertThat(datasources.get("p_modal1_ds2"), instanceOf(BrowserStorageDatasource.class));


        page = (StandardPage) routeAndGet("/p/modal2/", Page.class);
        submit = (CopyAction) page.getToolbar().getButton("submit").getAction();
        assertThat(submit.getPayload().getSource().getKey(), is("p_ds3"));
        assertThat(submit.getPayload().getTarget().getKey(), is("p_modal2_ds2"));
    }

    @Test
    void testParentDatasource() {
        PageContext pageContext = new PageContext("testParentDatasource", "/p");
        compile("net/n2oapp/framework/config/metadata/compile/datasource/parent/testParentDatasource.page.xml")
                .get(pageContext);

        // route page
        StandardPage routePage = (StandardPage) routeAndGet("/p/", Page.class);

        Map<String, AbstractDatasource> datasources = routePage.getDatasources();
        assertThat(datasources.size(), is(2));
        assertThat(datasources.get("p_ds1"), instanceOf(StandardDatasource.class));
        assertThat(datasources.get("p_ds2"), instanceOf(StandardDatasource.class));

        // modal page
        PageContext modalPageContext = route("/p/modal/", Page.class, PageContext.class);
        Map<String, String> parentDatasourceIdsMap = modalPageContext.getParentDatasourceIdsMap();
        assertThat(parentDatasourceIdsMap.size(), is(3));
        assertThat(parentDatasourceIdsMap.get("ds1"), is("p_ds1"));
        assertThat(parentDatasourceIdsMap.get("ds2"), is("p_ds2"));
        assertThat(parentDatasourceIdsMap.get("appDs"), is("appDs"));

        StandardPage modalPage = (StandardPage) compile("net/n2oapp/framework/config/metadata/compile/datasource/parent/testParentDatasourceModal.page.xml")
                .get(modalPageContext);

        datasources = modalPage.getDatasources();
        assertThat(datasources.size(), is(1));

        // modal2 page
        PageContext modal2PageContext = route("/p/modal/modal2/", Page.class, PageContext.class);
        parentDatasourceIdsMap = modal2PageContext.getParentDatasourceIdsMap();
        assertThat(parentDatasourceIdsMap.size(), is(3));
        assertThat(parentDatasourceIdsMap.get("ds1"), is("p_ds1"));
        assertThat(parentDatasourceIdsMap.get("ds3"), is("p_modal_ds3"));
        assertThat(parentDatasourceIdsMap.get("appDs"), is("appDs"));

        StandardPage modal2Page = (StandardPage) compile("net/n2oapp/framework/config/metadata/compile/datasource/parent/testParentDatasourceModal2.page.xml")
                .get(modal2PageContext);

        datasources = modal2Page.getDatasources();
        assertThat(datasources.size(), is(1));
        assertThat(datasources.get("p_modal_modal2_ds3"), instanceOf(StandardDatasource.class));
        assertThat(((Table) modal2Page.getRegions().get("single").get(0).getContent().get(0)).getDatasource(), is("p_ds1"));

        // throwing app-datasource from parent page
        modal2PageContext = route("/p/modal/modal2_app/", Page.class, PageContext.class);
        modal2Page = (StandardPage) compile("net/n2oapp/framework/config/metadata/compile/datasource/parent/testParentDatasourceModal2.page.xml")
                .get(modal2PageContext);

        datasources = modal2Page.getDatasources();
        assertThat(datasources.size(), is(1));
        assertThat(datasources.get("p_modal_modal2_app_ds3"), instanceOf(StandardDatasource.class));

        assertThat(((Table) modal2Page.getRegions().get("single").get(0).getContent().get(0)).getDatasource(), is("ds1"));

        // throwing parent-datasource from parent page
        modal2PageContext = route("/p/modal/modal2_parent/", Page.class, PageContext.class);
        modal2Page = (StandardPage) compile("net/n2oapp/framework/config/metadata/compile/datasource/parent/testParentDatasourceModal2.page.xml")
                .get(modal2PageContext);

        datasources = modal2Page.getDatasources();
        assertThat(datasources.size(), is(0));

        assertThat(((Table) modal2Page.getRegions().get("single").get(0).getContent().get(1)).getDatasource(), is("p_modal_ds3"));
    }

    @Test
    void testParentDatasourceWithSourceDatasource() {
        PageContext pageContext = new PageContext("testParentDsWithSourceDs", "/p");
        compile("net/n2oapp/framework/config/metadata/compile/datasource/parent/testParentDsWithSourceDs.page.xml")
                .get(pageContext);

        // route page
        StandardPage routePage = (StandardPage) routeAndGet("/p/", Page.class);

        Map<String, AbstractDatasource> datasources = routePage.getDatasources();
        assertThat(datasources.size(), is(2));
        assertThat(datasources.get("p_ds2"), instanceOf(StandardDatasource.class));
        assertThat(datasources.get("p_ds3"), instanceOf(StandardDatasource.class));

        // modal page
        PageContext modalPageContext = route("/p/modal/", Page.class, PageContext.class);
        Map<String, String> parentDatasourceIdsMap = modalPageContext.getParentDatasourceIdsMap();
        assertThat(parentDatasourceIdsMap.size(), is(2));
        assertThat(parentDatasourceIdsMap.get("ds2"), is("p_ds2"));
        assertThat(parentDatasourceIdsMap.get("ds3"), is("p_ds3"));

        StandardPage modalPage = (StandardPage) compile("net/n2oapp/framework/config/metadata/compile/datasource/parent/testParentDsWithSourceDsModal.page.xml")
                .get(modalPageContext);

        datasources = modalPage.getDatasources();
        assertThat(datasources.size(), is(1));
        assertThat(((InheritedDatasource) datasources.get("p_modal_modal_ds3")).getProvider().getSourceDs(), is("p_ds2"));
        assertThat(((EditListAction) ((MultiAction) modalPage.getToolbar().get("bottomRight").get(0).getButtons().get(0).getAction())
                .getPayload().getActions().get(0)).getPayload().getList().getDatasource(), is("p_ds2"));

        modalPageContext = route("/p/modal2/", Page.class, PageContext.class);
        parentDatasourceIdsMap = modalPageContext.getParentDatasourceIdsMap();
        assertThat(parentDatasourceIdsMap.size(), is(2));
        assertThat(parentDatasourceIdsMap.get("ds2"), is("p_ds2"));
        assertThat(parentDatasourceIdsMap.get("ds3"), is("p_ds3"));

        modalPage = (StandardPage) compile("net/n2oapp/framework/config/metadata/compile/datasource/parent/testParentDsWithSourceDsModal.page.xml")
                .get(modalPageContext);

        datasources = modalPage.getDatasources();
        assertThat(datasources.size(), is(1));
        assertThat(((InheritedDatasource) datasources.get("p_modal2_modal_ds3")).getProvider().getSourceDs(), is("p_ds3"));
        assertThat(((EditListAction) ((MultiAction) modalPage.getToolbar().get("bottomRight").get(0).getButtons().get(0).getAction())
                .getPayload().getActions().get(0)).getPayload().getList().getDatasource(), is("p_ds3"));
    }

    /**
     * На открываемой странице задан {@code <parent-datasource>}, а действие открытия
     * переопределяет его источник через source-datasource
     */
    @Test
    void testParentDatasourceOverriddenBySourceDatasource() {
        PageContext pageContext = new PageContext("testParentDsOverride", "/p");
        compile("net/n2oapp/framework/config/metadata/compile/datasource/parent/testParentDsOverride.page.xml",
                "net/n2oapp/framework/config/metadata/compile/datasource/parent/testParentDsOverrideModal.page.xml")
                .get(pageContext);

        StandardPage modalPage = (StandardPage) routeAndGet("/p/create2/", Page.class);
        assertThat(modalPage.getDatasources().size(), is(1));
        assertThat(getRefreshDatasource(modalPage), is("p_detail"));

        modalPage = (StandardPage) routeAndGet("/p/create/", Page.class);
        assertThat(modalPage.getDatasources().size(), is(1));
        assertThat(getRefreshDatasource(modalPage), is("p_master"));

        // parent-datasource доступен и на странице, открытой из модального окна
        PageContext nestedContext = route("/p/create/nested/", Page.class, PageContext.class);
        assertThat(nestedContext.getParentDatasourceIdsMap().get("parentDs"), is("p_master"));
        StandardPage nestedPage = (StandardPage) routeAndGet("/p/create/nested/", Page.class);
        assertThat(getRefreshDatasource(nestedPage), is("p_master"));
    }

    private static String getRefreshDatasource(StandardPage page) {
        Form form = (Form) page.getRegions().get("single").get(0).getContent().get(0);
        MultiAction action = (MultiAction) form.getToolbar().get("bottomRight").get(0).getButtons().get(0).getAction();
        RefreshAction refresh = (RefreshAction) action.getPayload().getActions().get(0);
        return ((RefreshPayload) refresh.getPayload()).getDatasource();
    }

    @Test
    void testExceptions() {
        PageContext context = new PageContext("testNonExistParentPage", "/p");
        try {
            compile("net/n2oapp/framework/config/metadata/compile/datasource/parent/testNonExistParentPage.page.xml")
                    .get(context);
            fail();
        } catch (N2oException e) {
            assertThat(e.getMessage(), is("На странице задан \"<parent-datasource>\", при этом она не имеет родительской страницы"));
        }

        context = new PageContext("testNonExistDatasourceInParentPage", "/p/modal");
        context.setParentDatasourceIdsMap(new HashMap<>());
        try {
            compile("net/n2oapp/framework/config/metadata/compile/datasource/parent/testNonExistDatasourceInParentPage.page.xml")
                    .get(context);
            fail();
        } catch (N2oException e) {
            assertThat(e.getMessage(), is("Элемент \"<parent-datasource>\" ссылается на несуществующий источник родительской страницы"));
        }
    }
}
