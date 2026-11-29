package net.n2oapp.framework.autotest.widget;

import net.n2oapp.framework.autotest.api.component.page.StandardPage;
import net.n2oapp.framework.autotest.api.component.region.TabsRegion;
import net.n2oapp.framework.autotest.api.component.snippet.Alert;
import net.n2oapp.framework.autotest.api.component.widget.StandardWidget;
import net.n2oapp.framework.autotest.api.component.widget.form.FormWidget;
import net.n2oapp.framework.autotest.api.component.widget.multi_form.MultiFormWidget;
import net.n2oapp.framework.autotest.api.component.widget.tree.TreeWidget;
import net.n2oapp.framework.autotest.api.component.widget.cards.CardsWidget;
import net.n2oapp.framework.autotest.api.component.widget.list.ListWidget;
import net.n2oapp.framework.autotest.api.component.widget.table.TableWidget;
import net.n2oapp.framework.autotest.api.component.widget.tiles.TilesWidget;
import net.n2oapp.framework.autotest.run.AutoTestBase;
import net.n2oapp.framework.config.N2oApplicationBuilder;
import net.n2oapp.framework.config.metadata.pack.N2oAllPack;
import net.n2oapp.framework.config.metadata.pack.N2oApplicationPack;
import net.n2oapp.framework.config.selective.CompileInfo;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Тестирование отображение ошибок
 */
class ErrorInWidgetsAT extends AutoTestBase {

    private static final String NO_DATA_MESSAGE = "Нет данных для отображения";

    @BeforeAll
    static void beforeClass() {
        configureSelenide();
    }

    @BeforeEach
    @Override
    public void setUp() {
        super.setUp();
    }

    @Override
    protected void configure(N2oApplicationBuilder builder) {
        super.configure(builder);
        builder.packs(new N2oApplicationPack(), new N2oAllPack());
    }

    @Test
    void testErrors() {
        setResourcePath("net/n2oapp/framework/autotest/widget/errors");
        builder.sources(new CompileInfo("net/n2oapp/framework/autotest/widget/errors/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/errors/test.query.xml"));

        StandardPage page = open(StandardPage.class);
        page.shouldExists();
        TabsRegion tabs = page.regions().region(0, TabsRegion.class);

        // table
        TableWidget table = openWidget(tabs, 0, TableWidget.class);
        table.columns().rows().shouldHaveSize(2);
        table.paging().shouldHaveTotalElements(5);

        searchAndCheckAlert(page, table);
        table.shouldHaveErrorMessage(NO_DATA_MESSAGE);
        table.paging().shouldNotExists();

        // cards
        CardsWidget cards = openWidget(tabs, 1, CardsWidget.class);
        cards.shouldHaveItems(2);
        cards.paging().shouldHaveTotalElements(5);

        searchAndCheckAlert(page, cards);
        cards.shouldHaveErrorMessage(NO_DATA_MESSAGE);
        cards.paging().shouldNotExists();

        // tiles
        TilesWidget tiles = openWidget(tabs, 2, TilesWidget.class);
        tiles.shouldHaveItems(2);
        tiles.paging().shouldHaveTotalElements(5);

        searchAndCheckAlert(page, tiles);
        tiles.shouldHaveErrorMessage(NO_DATA_MESSAGE);
        tiles.paging().shouldNotExists();

        // list
        ListWidget list = openWidget(tabs, 3, ListWidget.class);
        list.shouldHaveSize(2);
        list.paging().shouldHaveTotalElements(5);

        searchAndCheckAlert(page, list);
        list.shouldHaveErrorMessage(NO_DATA_MESSAGE);
        list.paging().shouldNotExists();

        // tree
        TreeWidget tree = openWidget(tabs, 4, TreeWidget.class);
        tree.shouldHaveItems(2);

        searchAndCheckAlert(page, tree);
        tree.shouldHaveErrorMessage(NO_DATA_MESSAGE);

        // form
        FormWidget form = openWidget(tabs, 5, FormWidget.class);
        form.fields().shouldHaveSize(2);

        searchAndCheckAlert(page, form);
        form.fields().shouldHaveSize(2);

        // multi-form
        MultiFormWidget multiForm = openWidget(tabs, 6, MultiFormWidget.class);
        multiForm.form(0).fields().shouldHaveSize(2);

        searchAndCheckAlert(page, multiForm);
        multiForm.form(0).fields().shouldHaveSize(2);
    }

    private <T extends StandardWidget> T openWidget(TabsRegion tabs, int index, Class<T> widgetClass) {
        TabsRegion.TabItem tab = tabs.tab(index);
        tab.click();
        tab.shouldBeActive();

        T widget = tab.content().widget(widgetClass);
        widget.shouldExists();
        return widget;
    }

    private void searchAndCheckAlert(StandardPage page, StandardWidget widget) {
        widget.toolbar().topLeft().button("Поиск").click();
        page.alerts(Alert.PlaceEnum.TOP).alert(0).shouldExists();
    }
}
