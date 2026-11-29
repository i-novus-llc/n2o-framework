package net.n2oapp.framework.autotest.widget;

import net.n2oapp.framework.autotest.api.component.page.StandardPage;
import net.n2oapp.framework.autotest.api.component.region.TabsRegion;
import net.n2oapp.framework.autotest.api.component.snippet.Alert;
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
        TabsRegion.TabItem tab = tabs.tab(0);
        TableWidget table = tab.content().widget(TableWidget.class);
        table.shouldExists();
        table.columns().rows().shouldHaveSize(2);
        table.paging().shouldHaveTotalElements(5);

        table.toolbar().topLeft().button("Поиск").click();
        page.alerts(Alert.PlaceEnum.TOP).alert(0).shouldExists();
        table.shouldHaveErrorMessage("Нет данных для отображения");
        table.paging().shouldNotExists();

        // cards
        tab = tabs.tab(1);
        tab.click();
        tab.shouldBeActive();
        CardsWidget cards = tab.content().widget(CardsWidget.class);
        cards.shouldExists();
        cards.shouldHaveItems(2);
        cards.paging().shouldHaveTotalElements(5);

        cards.toolbar().topLeft().button("Поиск").click();
        page.alerts(Alert.PlaceEnum.TOP).alert(0).shouldExists();
        cards.shouldHaveErrorMessage("Нет данных для отображения");
        cards.paging().shouldNotExists();

        // tiles
        tab = tabs.tab(2);
        tab.click();
        tab.shouldBeActive();
        TilesWidget tiles = tab.content().widget(TilesWidget.class);
        tiles.shouldExists();
        tiles.shouldHaveItems(2);
        tiles.paging().shouldHaveTotalElements(5);

        tiles.toolbar().topLeft().button("Поиск").click();
        page.alerts(Alert.PlaceEnum.TOP).alert(0).shouldExists();
        tiles.shouldHaveErrorMessage("Нет данных для отображения");
        tiles.paging().shouldNotExists();

        // list
        tab = tabs.tab(3);
        tab.click();
        tab.shouldBeActive();
        ListWidget list = tab.content().widget(ListWidget.class);
        list.shouldExists();
        list.shouldHaveSize(2);
        list.paging().shouldHaveTotalElements(5);

        list.toolbar().topLeft().button("Поиск").click();
        page.alerts(Alert.PlaceEnum.TOP).alert(0).shouldExists();
        list.shouldHaveErrorMessage("Нет данных для отображения");
        list.paging().shouldNotExists();

        // tree
        tab = tabs.tab(4);
        tab.click();
        tab.shouldBeActive();
        TreeWidget tree = tab.content().widget(TreeWidget.class);
        tree.shouldExists();
        tree.shouldHaveItems(2);

        tree.toolbar().topLeft().button("Поиск").click();
        page.alerts(Alert.PlaceEnum.TOP).alert(0).shouldExists();
        tree.shouldHaveErrorMessage("Нет данных для отображения");

        // form
        tab = tabs.tab(5);
        tab.click();
        tab.shouldBeActive();
        FormWidget form = tab.content().widget(FormWidget.class);
        form.shouldExists();
        form.fields().shouldHaveSize(2);

        form.toolbar().topLeft().button("Поиск").click();
        page.alerts(Alert.PlaceEnum.TOP).alert(0).shouldExists();
        form.fields().shouldHaveSize(2);

        // multi-form
        tab = tabs.tab(6);
        tab.click();
        tab.shouldBeActive();
        MultiFormWidget multiForm = tab.content().widget(MultiFormWidget.class);
        multiForm.shouldExists();
        multiForm.form(0).fields().shouldHaveSize(2);

        multiForm.toolbar().topLeft().button("Поиск").click();
        page.alerts(Alert.PlaceEnum.TOP).alert(0).shouldExists();
        multiForm.form(0).fields().shouldHaveSize(2);
    }
}
