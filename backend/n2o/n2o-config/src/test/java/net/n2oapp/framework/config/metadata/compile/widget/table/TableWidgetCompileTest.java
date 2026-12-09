package net.n2oapp.framework.config.metadata.compile.widget.table;

import net.n2oapp.framework.api.data.validation.MandatoryValidation;
import net.n2oapp.framework.api.exception.N2oException;
import net.n2oapp.framework.api.exception.SeverityTypeEnum;
import net.n2oapp.framework.api.metadata.ReduxModelEnum;
import net.n2oapp.framework.api.metadata.datasource.AbstractDatasource;
import net.n2oapp.framework.api.metadata.datasource.StandardDatasource;
import net.n2oapp.framework.api.metadata.global.dao.validation.N2oValidation;
import net.n2oapp.framework.api.metadata.global.view.action.control.TargetEnum;
import net.n2oapp.framework.api.metadata.global.view.widget.table.*;
import net.n2oapp.framework.api.metadata.global.view.widget.table.column.AlignmentEnum;
import net.n2oapp.framework.api.metadata.global.view.widget.table.column.ColumnFixedPositionEnum;
import net.n2oapp.framework.api.metadata.global.view.widget.table.column.MoveModeEnum;
import net.n2oapp.framework.api.metadata.local.CompiledQuery;
import net.n2oapp.framework.api.metadata.meta.BindLink;
import net.n2oapp.framework.api.metadata.meta.Dependency;
import net.n2oapp.framework.api.metadata.meta.ModelLink;
import net.n2oapp.framework.api.metadata.meta.action.LinkAction;
import net.n2oapp.framework.api.metadata.meta.action.RoutablePayload;
import net.n2oapp.framework.api.metadata.meta.cell.AbstractCell;
import net.n2oapp.framework.api.metadata.meta.cell.BadgeCell;
import net.n2oapp.framework.api.metadata.meta.cell.Cell;
import net.n2oapp.framework.api.metadata.meta.cell.TextCell;
import net.n2oapp.framework.api.metadata.meta.control.DefaultValues;
import net.n2oapp.framework.api.metadata.meta.control.InputText;
import net.n2oapp.framework.api.metadata.meta.control.ValidationTypeEnum;
import net.n2oapp.framework.api.metadata.meta.page.Page;
import net.n2oapp.framework.api.metadata.meta.page.PageRoutes;
import net.n2oapp.framework.api.metadata.meta.page.SimplePage;
import net.n2oapp.framework.api.metadata.meta.page.StandardPage;
import net.n2oapp.framework.api.metadata.meta.toolbar.Toolbar;
import net.n2oapp.framework.api.metadata.meta.widget.table.*;
import net.n2oapp.framework.api.metadata.meta.widget.toolbar.AbstractButton;
import net.n2oapp.framework.api.metadata.meta.widget.toolbar.Submenu;
import net.n2oapp.framework.config.N2oApplicationBuilder;
import net.n2oapp.framework.config.metadata.compile.context.PageContext;
import net.n2oapp.framework.config.metadata.compile.context.QueryContext;
import net.n2oapp.framework.config.metadata.compile.context.WidgetContext;
import net.n2oapp.framework.config.metadata.pack.*;
import net.n2oapp.framework.config.selective.CompileInfo;
import net.n2oapp.framework.config.test.SourceCompileTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Тестирование компиляции виджета Таблица
 */
class TableWidgetCompileTest extends SourceCompileTestBase {

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
    }

    @Override
    protected void configure(N2oApplicationBuilder builder) {
        super.configure(builder);
        builder.packs(
                new N2oPagesPack(),
                new N2oWidgetsPack(),
                new N2oRegionsPack(),
                new N2oAllDataPack(),
                new N2oFieldSetsPack(),
                new N2oControlsPack(),
                new N2oCellsPack(),
                new N2oActionsPack()
        );
        builder.sources(
                new CompileInfo("net/n2oapp/framework/config/metadata/compile/widgets/testTable5Compile.query.xml"),
                new CompileInfo("net/n2oapp/framework/config/metadata/compile/widgets/testTable4SortableCompile.query.xml"),
                new CompileInfo("net/n2oapp/framework/config/metadata/compile/stub/utBlank.object.xml"),
                new CompileInfo("net/n2oapp/framework/config/metadata/compile/stub/utBlank.query.xml"),
                new CompileInfo("net/n2oapp/framework/config/metadata/compile/stub/utBlank.page.xml")
        );
    }

    /**
     * Проверка, что при отсутствии фильтра в query.xml для обязательного поля фильтра таблицы
     * выбрасывается N2oException с понятным сообщением
     */
    @Test
    void testRequiredFilterNotInQuery() {
        var pipeline = compile("net/n2oapp/framework/config/metadata/compile/widgets/filter/testTableRequiredFilterNotInQuery.page.xml",
                "net/n2oapp/framework/config/metadata/compile/widgets/filter/testTableRequiredFilterNotInQuery.query.xml");
        var pageContext = new PageContext("testTableRequiredFilterNotInQuery");

        N2oException exception = assertThrows(N2oException.class,
                () -> pipeline.get(pageContext));
        assertEquals("В таблице 'w1' для обязательного фильтра 'type' не задан фильтр в выборке 'testTableRequiredFilterNotInQuery'",
                exception.getMessage());
    }

    @Test
    void testTable() {
        StandardPage page = (StandardPage) compile("net/n2oapp/framework/config/metadata/compile/widgets/testTable5Compile.page.xml")
                .get(new PageContext("testTable5Compile"));
        Table<?> table = (Table<?>) page.getRegions().get("single").getFirst().getContent().getFirst();
        assertThat(table.getId(), is("testTable5Compile_w1"));
        assertThat(table.getSaveSettings(), is(false));
        checkToolbar(table.getToolbar());
        checkColumnsAndCells(table);

        assertThat(table.getComponent().getBody().getRow().getSrc(), is("TableRow"));
        assertThat(table.getComponent().getBody().getRow().getElementAttributes().get("className"), is("red"));
        assertThat(((Map<String, String>) table.getComponent().getBody().getRow().getElementAttributes().get("style")).get("color"), is("blue"));

        QueryContext queryContext = route("/testTable5Compile/w1/", CompiledQuery.class, QueryContext.class);
        assertThat(queryContext.getValidations(), notNullValue());
        assertThat(queryContext.getValidations().size(), is(1));
        assertThat(queryContext.getValidations().getFirst(), instanceOf(MandatoryValidation.class));
        assertThat(queryContext.getValidations().getFirst().getMoment(), is(N2oValidation.ServerMomentEnum.BEFORE_QUERY));
        assertThat(queryContext.getMessagesForm(), is("testTable5Compile_w1"));

        assertThat(table.getLayout().getStickyHeader(), is(false));
        assertThat(table.getLayout().getStickyFooter(), is(false));
        assertThat(table.getLayout().getScrollbarPosition(), is(ScrollbarPositionTypeEnum.BOTTOM));
        assertThat(table.getWidth(), is("400px"));
        assertThat(table, allOf(
                hasProperty("component", allOf(
                        hasProperty("rowSelection", is(RowSelectionEnum.CHECKBOX)),
                        hasProperty("autoSelect", is(true)),
                        hasProperty("height", is("200px")),
                        hasProperty("textWrap", is(false))
                )),
                hasProperty("filtersDatasourceId", is("testTable5Compile_filtersDs"))
        ));

        Dependency enabled = table.getDependency().getEnabled().getFirst();
        assertThat(enabled.getOn(), is("models.filter['testTable5Compile_w1']"));
        assertThat(enabled.getCondition(), is("name == 'test2'"));
        Dependency visible = table.getDependency().getVisible().getFirst();
        assertThat(visible.getOn(), is("models.filter['testTable5Compile_filtersDs']"));
        assertThat(visible.getCondition(), is("name == 'test1'"));
    }

    private static void checkToolbar(Toolbar toolbar) {
        List<AbstractButton> buttons = toolbar.get("topLeft").getFirst().getButtons();
        assertThat(buttons.size(), is(3));
        assertThat(buttons.getFirst().getId(), is("testAction_0"));
        assertThat(buttons.getFirst().getStyle().get("paddingTop"), is("0"));
        assertThat(buttons.get(1).getId(), is("testTable5Compile_mi2"));
        assertThat(((Submenu) buttons.get(1)).getShowToggleIcon(), is(true));
        assertThat(((Submenu) buttons.get(1)).getContent().getFirst().getId(), is("testAction2_3"));
        assertThat(((Submenu) buttons.get(1)).getContent().getFirst().getStyle().get("pageBreakBefore"), is("avoid"));
        assertThat(((Submenu) buttons.get(1)).getContent().getFirst().getStyle().get("paddingTop"), is("0"));
        assertThat(toolbar.getButton("but"), notNullValue());
    }

    private static void checkColumnsAndCells(Table<?> table) {
        //columns
        assertThat(table.getComponent().getHeader().getCells().size(), is(7));

        BaseColumn column = (BaseColumn) table.getComponent().getHeader().getCells().getFirst();
        assertThat(column.getLabel(), is("id"));
        assertThat(column.getSrc(), is("MyTableHeader"));
        assertThat(column.getElementAttributes().get("className"), is("my-table-header"));
        assertThat(column.getElementAttributes().get("style"), notNullValue());
        assertThat(((Map<String, String>) column.getElementAttributes().get("style")).get("color"), is("red"));
        assertThat(column.getFixed(), is(ColumnFixedPositionEnum.RIGHT));

        column = (BaseColumn) table.getComponent().getHeader().getCells().get(1);
        assertThat(column.getSrc(), is("TextTableHeader"));
        assertThat(column.getElementAttributes().get("className"), is(nullValue()));
        assertThat(column.getElementAttributes().get("style"), nullValue());

        column = (BaseColumn) table.getComponent().getHeader().getCells().get(4);
        assertThat(column.getLabel(), is("label"));

        column = (BaseColumn) table.getComponent().getHeader().getCells().get(5);
        assertThat(column.getLabel(), is("textFieldId"));

        column = (BaseColumn) table.getComponent().getHeader().getCells().get(6);
        assertThat(column.getLabel(), is("label"));

        //cells
        assertThat(table.getComponent().getBody().getCells().size(), is(7));
        AbstractCell firstCell = (AbstractCell) table.getComponent().getBody().getCells().getFirst();
        assertThat(firstCell.getElementAttributes().get("style"), notNullValue());
        assertThat(((Map<String, String>) firstCell.getElementAttributes().get("style")).get("marginLeft"), is("10px"));
        assertThat(firstCell.getElementAttributes().get("className"), is("`test == 1 ? 'css1' : test == 2 ? 'css2' : 'css3'`"));
        assertThat(((TextCell) firstCell).getFormat(), is("password"));
        assertThat(table.getComponent().getBody().getCells().get(2).getId(), is("cell2"));
        assertThat(table.getComponent().getBody().getCells().get(3).getId(), is("cell3"));
    }

    @Test
    void testRowColor() {
        Table<?> table = (Table<?>) compile("net/n2oapp/framework/config/metadata/compile/widgets/testTable4RowColorCompile.widget.xml")
                .get(new WidgetContext("testTable4RowColorCompile"));
        assertThat(table.getComponent().getBody().getRow().getElementAttributes().get("className"),
                is("`gender.id == 1 ? 'red' : gender.id == 2 ? 'blue' : gender.id == 3 ? 'white' : 'green'`"));
    }

    @Test
    void testLayout() {
        Table<?> table = (Table<?>) compile("net/n2oapp/framework/config/metadata/compile/widgets/testTableLayout.widget.xml")
                .get(new WidgetContext("testTableLayout"));
        assertThat(table.getLayout().getStickyHeader(), is(true));
        assertThat(table.getLayout().getStickyFooter(), is(true));
        assertThat(table.getLayout().getScrollbarPosition(), is(ScrollbarPositionTypeEnum.TOP));
    }

    @Test
    void testRowClick() {
        StandardPage page = (StandardPage) compile("net/n2oapp/framework/config/metadata/compile/widgets/testTable4RowClickCompile.page.xml")
                .get(new PageContext("testTable4RowClickCompile"));
        List<TableWidgetComponent> rowClicks = new ArrayList<>();
        page.getRegions().get("single").getFirst().getContent().forEach(c -> rowClicks.add(((Table<?>) c).getComponent()));

        assertThat(rowClicks.size(), is(10));
        assertThat(rowClicks.getFirst().getBody().getRow().getClick(), nullValue());
        assertThat(rowClicks.get(1).getBody().getRow().getClick().getEnablingCondition(), nullValue(String.class));
        assertThat(rowClicks.get(2).getBody().getRow().getClick().getEnablingCondition(), is("false"));
        assertThat(rowClicks.get(3).getBody().getRow().getClick().getEnablingCondition(), is("true"));
        assertThat(rowClicks.get(4).getBody().getRow().getClick().getEnablingCondition(), is("1==1"));
        assertThat(rowClicks.get(5).getBody().getRow().getClick().getEnablingCondition(), is("false"));
        assertThat(rowClicks.get(6).getBody().getRow().getClick().getEnablingCondition(), is("true"));
        assertThat(rowClicks.get(7).getBody().getRow().getClick().getEnablingCondition(), is("1==1"));
        assertThat(rowClicks.get(8).getBody().getRow().getClick().getAction(), notNullValue());
    }

    @Test
    void testRowOverlay() {
        Table<?> table = (Table<?>) compile("net/n2oapp/framework/config/metadata/compile/widgets/testTable5RowOverlayCompile.widget.xml")
                .get(new WidgetContext("testTable5RowOverlayCompile"));
        assertThat(table.getComponent().getBody().getRow().getOverlay().getClassName(), is("top"));
        LinkAction linkAction = (LinkAction) table.getComponent().getBody().getRow().getOverlay().getToolbar().getFirst().getButtons().getFirst().getAction();
        assertThat(linkAction.getUrl(), is("/test"));
        assertThat(linkAction.getTarget(), is(TargetEnum.APPLICATION));
        assertThat(linkAction.getPathMapping().size(), is(0));
        assertThat(linkAction.getQueryMapping().size(), is(0));
    }

    @Test
    void testSortableColumns() {
        Table<?> table = (Table<?>) ((SimplePage) compile("net/n2oapp/framework/config/metadata/compile/widgets/testTable4SortableCompile.page.xml",
                "net/n2oapp/framework/config/metadata/compile/stub/utBlank.page.xml")
                .get(new PageContext("testTable4SortableCompile"))).getWidget();
        assertThat(table.getId(), is("testTable4SortableCompile_w1"));
        assertThat(table.getComponent().getHeader().getCells().size(), is(7));
        List<AbstractColumn> columns = table.getComponent().getHeader().getCells();

        assertThat(columns.getFirst().getId(), is("id"));

        assertThat(((BaseColumn) columns.getFirst()).getLabel(), is("id_name"));
        assertThat(((BaseColumn) columns.getFirst()).getSortingParam(), is("id"));

        assertThat(columns.get(1).getId(), is("col"));
        assertThat(((BaseColumn) columns.get(1)).getLabel(), is("col_label"));

        assertThat(columns.get(2).getId(), is("name"));
        assertThat(((BaseColumn) columns.get(2)).getLabel(), is("name"));
        assertThat(((BaseColumn) columns.get(2)).getSortingParam(), is("id"));

        assertThat(columns.get(3).getId(), is("comments"));
        assertThat(((BaseColumn) columns.get(3)).getLabel(), is("comments"));

        assertThat(columns.get(4).getId(), is("notInQuery"));
        assertThat(((BaseColumn) columns.get(4)).getLabel(), is("notInQueryLabel"));

        QueryContext context = route("/testTable4SortableCompile/w1/", CompiledQuery.class, QueryContext.class);
        assertThat(context.getSortingMap().get("sorting.id"), is("id"));
        assertThat(context.getSortingMap().get("sorting.name"), is("name"));

        assertThat(table.getComponent().getRowSelection(), is(RowSelectionEnum.RADIO));
        assertThat(table.getComponent().getTextWrap(), is(true));
    }

    @Test
    void testFilters() {
        StandardPage page = (StandardPage) compile("net/n2oapp/framework/config/metadata/compile/widgets/testTable4FiltersCompile.page.xml")
                .get(new PageContext("testTable4FiltersCompile", "/page"));
        QueryContext queryCtx = route("/page/main/", CompiledQuery.class, QueryContext.class);

        //pre-filter name
        ModelLink nameLink = ((StandardDatasource) page.getDatasources().get("page_main")).getProvider().getQueryMapping().get("nameParam");
        assertThat(nameLink.normalizeLink(), is("models.filter['page_main'].name"));
        assertThat(page.getRoutes().getQueryMapping().get("nameParam").getOnSet(), is(nameLink));
        assertThat(queryCtx.getFilters().stream().anyMatch(f -> f.getFilterId().equals("name")), is(true));

        //table filter birthday
        ModelLink birthdayBeginLink = ((StandardDatasource) page.getDatasources().get("page_main")).getProvider().getQueryMapping().get("main_birthday_begin");
        ModelLink birthdayEndLink = ((StandardDatasource) page.getDatasources().get("page_main")).getProvider().getQueryMapping().get("main_birthday_end");
        assertThat(birthdayBeginLink.normalizeLink(), is("models.filter['page_main'].birthday.begin"));
        assertThat(birthdayEndLink.normalizeLink(), is("models.filter['page_main'].birthday.end"));
        assertThat(page.getRoutes().getQueryMapping().get("main_birthday_begin").getOnSet(), is(birthdayBeginLink));
        assertThat(page.getRoutes().getQueryMapping().get("main_birthday_end").getOnSet(), is(birthdayEndLink));
        assertThat(queryCtx.getFilters().stream().anyMatch(f -> f.getFilterId().equals("birthday.begin")), is(true));
        assertThat(queryCtx.getFilters().stream().anyMatch(f -> f.getFilterId().equals("birthday.end")), is(true));

        //table filter gendersLink
        ModelLink gendersLink = ((StandardDatasource) page.getDatasources().get("page_main")).getProvider().getQueryMapping().get("main_genders_id");
        assertThat(gendersLink.getLink(), is("models.filter['page_main']"));
        assertThat(gendersLink.getValue(), is("`genders.map(function(t){return t.id})`"));
        assertThat(page.getRoutes().getQueryMapping().get("main_genders_id").getOnSet(), is(gendersLink));
        assertThat(queryCtx.getFilters().stream().anyMatch(f -> f.getFilterId().equals("genders*.id")), is(true));
    }

    @Test
    void testTable5FiltersCompile() {
        StandardPage page = (StandardPage) compile("net/n2oapp/framework/config/metadata/compile/widgets/testTable5FiltersCompile.page.xml")
                .get(new PageContext("testTable5FiltersCompile"));
        AbstractTable.Filter filter = ((Table<?>) page.getRegions().get("single").getFirst().getContent().getFirst()).getFilter();
        assertThat(filter.getFilterPlace(), is(FilterPositionEnum.LEFT));
        assertThat(filter.getFetchOnClear(), is(false));
        assertThat(filter.getFetchOnChange(), is(true));
        assertThat(filter.getFetchOnEnter(), is(false));
        assertThat(filter.getFilterButtonId(), is("filter"));
        assertThat(filter.getFilterFieldsets().size(), is(1));
        assertThat(filter.getBlackResetList().size(), is(0));
    }

    @Test
    void testTableEmptyFiltersCompile() {
        StandardPage page = (StandardPage) compile("net/n2oapp/framework/config/metadata/compile/widgets/testTableEmptyFiltersCompile.page.xml")
                .get(new PageContext("testTableEmptyFiltersCompile"));
        Table<?> table = (Table<?>) page.getRegions().get("single").getFirst().getContent().getFirst();
        assertThat(table.getFilter(), nullValue());
    }

    @Test
    void testDefaultValues() {
        Page page = compile("net/n2oapp/framework/config/metadata/compile/widgets/testTableCompileFilters.page.xml")
                .get(new PageContext("testTableCompileFilters"));
        assertThat(page.getModels().size(), is(8));
        assertThat(((DefaultValues) page.getModels().get("filter['testTableCompileFilters_testTable'].birthday").getValue()).getValues().get("begin"), is("21.10.2018"));
        assertThat(((DefaultValues) page.getModels().get("filter['testTableCompileFilters_testTable'].birthday").getValue()).getValues().get("end"), is("22.11.2018"));
        assertThat(page.getModels().get("filter['testTableCompileFilters_testTable'].name").getValue(), is("test"));
        assertThat(((DefaultValues) page.getModels().get("filter['testTableCompileFilters_testTable'].gender").getValue()).getValues().get("name"), is("test"));
        assertThat(((DefaultValues) page.getModels().get("filter['testTableCompileFilters_testTable'].gender").getValue()).getValues().get("id"), is(1));
        assertThat(page.getModels().get("filter['testTableCompileFilters_testTable'].age").getValue(), is(18));
        assertThat(page.getModels().get("filter['testTableCompileFilters_testTable'].amount").getValue(), is("100.99"));
        assertThat(page.getModels().get("filter['testTableCompileFilters_testTable'].hidden").getValue(), is("test"));
        assertThat(page.getModels().get("filter['testTableCompileFilters_testTable'].name2").getValue(), is("`today()`"));
        assertThat(((DefaultValues) page.getModels().get("filter['testTableCompileFilters_testTable'].birthday2").getValue()).getValues().get("begin"), is("`today()`"));
    }

    @Test
    void testColumnsWidth() {
        Table<?> table = (Table<?>) ((SimplePage) compile("net/n2oapp/framework/config/metadata/compile/widgets/testTable4SortableCompile.page.xml",
                "net/n2oapp/framework/config/metadata/compile/stub/utBlank.page.xml")
                .get(new PageContext("testTable4SortableCompile"))).getWidget();
        assertThat(table.getId(), is("testTable4SortableCompile_w1"));
        assertThat(table.getComponent().getHeader().getCells().size(), is(7));
        List<AbstractColumn> columns = table.getComponent().getHeader().getCells();

        assertThat(((BaseColumn) columns.getFirst()).getElementAttributes().get("width"), is("100px"));
        assertThat(((BaseColumn) columns.get(1)).getElementAttributes().get("width"), nullValue());
        assertThat(((BaseColumn) columns.get(6)).getElementAttributes().get("width"), is("200px"));
    }

    @Test
    void testRequiredPrefilters() {
        compile("net/n2oapp/framework/config/metadata/compile/widgets/testTableRequiredPrefilters.page.xml")
                .get(new PageContext("testTableRequiredPrefilters"));
        QueryContext queryContext = route("/testTableRequiredPrefilters/w1/", CompiledQuery.class, QueryContext.class);

        assertThat(queryContext.getValidations().getFirst().getId(), is("genders*.id"));
        assertThat(queryContext.getValidations().getFirst().getFieldId(), is("genders*.id"));
        assertThat(queryContext.getValidations().getFirst().getMoment(), is(N2oValidation.ServerMomentEnum.BEFORE_QUERY));
        assertThat(queryContext.getValidations().getFirst().getSeverity(), is(SeverityTypeEnum.DANGER));
    }

    @Test
    void testColumnVisibility() {
        StandardPage page = (StandardPage) compile("net/n2oapp/framework/config/metadata/compile/widgets/testTableColumnVisibility.page.xml")
                .get(new PageContext("testTableColumnVisibility"));

        List<AbstractColumn> columns = ((Table<?>) page.getRegions().get("single").getFirst().getContent().getFirst()).getComponent().getHeader().getCells();
        assertThat(columns.size(), is(7));

        // 0: visible="{abc == 1}"
        assertThat(((BaseColumn) columns.getFirst()).getVisible(), nullValue());
        assertThat(((BaseColumn) columns.getFirst()).getConditions().get(ValidationTypeEnum.VISIBLE).getFirst().getExpression(), is("abc == 1"));
        assertThat(((BaseColumn) columns.getFirst()).getConditions().get(ValidationTypeEnum.VISIBLE).getFirst().getModelLink(), is("models.filter['testTableColumnVisibility_table']"));

        // 1: visible="true"
        assertThat(((BaseColumn) columns.get(1)).getVisible(), is(Boolean.TRUE));

        // 2: пустая
        assertThat(((BaseColumn) columns.get(2)).getVisible(), nullValue());

        // 3: visibility из тела
        assertThat(((BaseColumn) columns.get(3)).getConditions().get(ValidationTypeEnum.VISIBLE).getFirst().getExpression(), is("type == 1"));
        assertThat(((BaseColumn) columns.get(3)).getConditions().get(ValidationTypeEnum.VISIBLE).getFirst().getModelLink(), is("models.resolve['testTableColumnVisibility_form']"));

        // 4: visibility из файла
        assertThat(((BaseColumn) columns.get(4)).getConditions().get(ValidationTypeEnum.VISIBLE).getFirst().getExpression(), is("type == 0"));

        // 5: Вложенная колонка внутри <multi-column>
        MultiColumn multiColumn = (MultiColumn) columns.get(5);
        BaseColumn multiSubCol = multiColumn.getChildren().getFirst();
        assertThat(multiSubCol.getConditions().get(ValidationTypeEnum.VISIBLE).getFirst().getExpression(), is("type == 0"));

        // 6: Вложенная колонка внутри <dnd-column>
        DndColumn dndColumn = (DndColumn) columns.get(6);
        BaseColumn dndSubCol = dndColumn.getChildren().getFirst();
        assertThat(dndSubCol.getConditions().get(ValidationTypeEnum.VISIBLE).getFirst().getExpression(), is("type == 0"));
    }

    @Test
    void testFilterColumns() {
        SimplePage page = (SimplePage) compile("net/n2oapp/framework/config/metadata/compile/widgets/testFilterColumns.page.xml")
                .get(new PageContext("testFilterColumns"));

        StandardDatasource ds = (StandardDatasource) page.getDatasources().get("testFilterColumns_w1");
        assertThat(ds.getValidations(ReduxModelEnum.FILTER).get("name").getFirst().getEnablingConditions().getFirst(), is("name || name === 0"));

        List<AbstractColumn> columns = ((Table<?>) page.getWidget()).getComponent().getHeader().getCells();
        assertThat(columns.getFirst(), instanceOf(AbstractColumn.class));
        assertThat(columns.getFirst().getId(), is("name"));
        assertThat(columns.getFirst().getFixed(), is(ColumnFixedPositionEnum.RIGHT));
        assertThat(((BaseColumn) columns.getFirst()).getLabel(), is("label"));
        assertThat(((SimpleColumn) columns.getFirst()).getFilterable(), is(true));
        assertThat(((SimpleColumn) columns.getFirst()).getFilterField().getControl(), instanceOf(InputText.class));
        assertThat(((SimpleColumn) columns.getFirst()).getFilterField().getStyle().get("color"), is("red"));
        assertThat(((SimpleColumn) columns.getFirst()).getFilterField().getId(), is("name"));

        PageRoutes.Query query = page.getRoutes().getQueryMapping().get("w1_name");
        assertThat(query.getOnSet().getLink(), is("models.filter['testFilterColumns_w1']"));
        assertThat(query.getOnSet().getValue(), is("`name`"));

        BindLink link = ((StandardDatasource) page.getDatasources().get("testFilterColumns_w1")).getProvider().getQueryMapping().get("w1_name");
        assertThat(link.getValue(), is("`name`"));
        assertThat(link.getLink(), is("models.filter['testFilterColumns_w1']"));

        List<Cell> cells = ((Table<?>) page.getWidget()).getComponent().getBody().getCells();
        assertThat(cells.getFirst(), instanceOf(BadgeCell.class));
        assertThat(cells.getFirst().getId(), is("name"));
        assertThat(cells.get(1), instanceOf(TextCell.class));
        assertThat(cells.get(1).getId(), is("age"));

    }

    @Test
    void testMultiColumn() {
        SimplePage page = (SimplePage) compile("net/n2oapp/framework/config/metadata/compile/widgets/testMultiColumn.page.xml")
                .get(new PageContext("testMultiColumn"));

        List<AbstractColumn> abstractColumns = ((Table<?>) page.getWidget()).getComponent().getHeader().getCells();
        assertThat(abstractColumns.size(), is(2));
        assertThat(abstractColumns.getFirst().getId(), is("test1"));

        assertThat(abstractColumns.get(1).getId(), is("cell1"));
        assertThat(abstractColumns.get(1).getFixed(), is(ColumnFixedPositionEnum.RIGHT));
        assertThat(((BaseColumn) abstractColumns.get(1)).getLabel(), is("label"));
        assertThat(((MultiColumn) abstractColumns.get(1)).getMultiHeader(), is(true));

        List<BaseColumn> baseColumns = ((MultiColumn) abstractColumns.get(1)).getChildren();
        assertThat(baseColumns.size(), is(3));
        assertThat(((MultiColumn) baseColumns.getFirst()).getMultiHeader(), is(true));
        assertThat(baseColumns.getFirst().getSrc(), is("MyTableHeader"));
        assertThat(baseColumns.getFirst().getElementAttributes().get("className"), is("my-table-header"));
        assertThat(baseColumns.getFirst().getElementAttributes().get("style"), notNullValue());
        assertThat(((Map<String, String>) baseColumns.getFirst().getElementAttributes().get("style")).get("color"), is("red"));

        assertThat(baseColumns.get(1).getId(), is("test4"));

        assertThat(baseColumns.get(2).getId(), is("name"));
        assertThat(((SimpleColumn) baseColumns.get(2)).getFilterable(), is(true));
        assertThat(((SimpleColumn) baseColumns.get(2)).getFilterField().getControl(), instanceOf(InputText.class));
        assertThat(((SimpleColumn) baseColumns.get(2)).getFilterField().getId(), is("name"));

        // проверка компиляции фильтруемого столбца внутри мульти-столбца
        PageRoutes.Query query = page.getRoutes().getQueryMapping().get("table_name");
        assertThat(query.getOnSet().getLink(), is("models.filter['testMultiColumn_table']"));
        assertThat(query.getOnSet().getValue(), is("`name`"));

        BindLink link = ((StandardDatasource) page.getDatasources().get("testMultiColumn_table")).getProvider().getQueryMapping().get("table_name");
        assertThat(link.getValue(), is("`name`"));
        assertThat(link.getLink(), is("models.filter['testMultiColumn_table']"));

        baseColumns = ((MultiColumn) baseColumns.getFirst()).getChildren();
        assertThat(baseColumns.size(), is(2));
        assertThat(baseColumns.getFirst().getId(), is("test2"));

        assertThat(baseColumns.get(1).getId(), is("test3"));
    }

    @Test
    void testDndColumn() {
        builder.properties("n2o.api.widget.table.save_settings=true");
        SimplePage page = (SimplePage) compile("net/n2oapp/framework/config/metadata/compile/widgets/testDndColumn.page.xml")
                .get(new PageContext("testDndColumn"));
        Table<?> table = ((Table<?>) page.getWidget());
        assertThat(table.getSaveSettings(), is(true));
        List<AbstractColumn> abstractColumns = ((Table<?>) page.getWidget()).getComponent().getHeader().getCells();
        assertThat(abstractColumns.size(), is(2));
        assertThat(abstractColumns.getFirst().getId(), is("test1"));
        assertThat(abstractColumns.getFirst(), instanceOf(SimpleColumn.class));

        assertThat(abstractColumns.get(1).getId(), is("cell1"));
        assertThat(abstractColumns.get(1).getFixed(), is(ColumnFixedPositionEnum.RIGHT));
        assertThat(((DndColumn) abstractColumns.get(1)).getMoveMode(), is(MoveModeEnum.TABLE));

        List<SimpleColumn> dndColumns = ((DndColumn) abstractColumns.get(1)).getChildren();
        assertThat(dndColumns.size(), is(2));
        assertThat(dndColumns.getFirst().getId(), is("test4"));
        assertThat(dndColumns.getFirst(), instanceOf(SimpleColumn.class));
        assertThat(dndColumns.get(1).getId(), is("name"));
        assertThat(dndColumns.get(1), instanceOf(SimpleColumn.class));
        assertThat(dndColumns.get(1).getFilterable(), is(true));
    }

    @Test
    void testPaginationDefaultParams() {
        Table<?> table = (Table<?>) compile("net/n2oapp/framework/config/metadata/compile/widgets/testTable4PaginationDefault.widget.xml")
                .get(new WidgetContext("testTable4PaginationDefault"));
        Pagination pagination = table.getPaging();
        checkDefaultPagingParams(pagination);
    }

    @Test
    void testPaginationMissing() {
        Table<?> table = (Table<?>) compile("net/n2oapp/framework/config/metadata/compile/widgets/testTable4PaginationMissing.widget.xml")
                .get(new WidgetContext("testTable4PaginationMissing"));
        Pagination pagination = table.getPaging();
        checkDefaultPagingParams(pagination);
    }

    @Test
    void testPaginationNonDefaultParams() {
        Table<?> table = (Table<?>) compile("net/n2oapp/framework/config/metadata/compile/widgets/testTable4PaginationNonDefault.widget.xml")
                .get(new WidgetContext("testTable4PaginationNonDefault"));
        Pagination pagination = table.getPaging();

        assertThat(pagination.getPrev(), is(true));
        assertThat(pagination.getNext(), is(true));
        assertThat(pagination.getShowCount(), is(ShowCountTypeEnum.BY_REQUEST));
        assertThat(pagination.getShowLast(), is(false));
        assertThat(pagination.getPrevLabel(), is("prev"));
        assertThat(pagination.getPrevIcon(), is("fa fa-angle-left"));
        assertThat(pagination.getNextLabel(), is("next"));
        assertThat(pagination.getNextIcon(), is("fa fa-angle-right"));
        assertThat(pagination.getClassName(), is("class"));
        assertThat(pagination.getStyle(), is(Map.of("width", "15", "height", "10")));
        assertThat(pagination.getPlace(), is(PlaceEnum.TOP_LEFT));
        assertThat(pagination.getCountDataProvider().getUrl(), is("n2o/count/testTable4PaginationNonDefault/"));
    }

    @Test
    void testHeaderLabelInitialization() {
        StandardPage page = (StandardPage) compile("net/n2oapp/framework/config/metadata/compile/widgets/testTable4HeaderLabels.page.xml")
                .get(new PageContext("testTable4HeaderLabels"));

        List<AbstractColumn> columns = ((Table<?>) page.getRegions().get("single").getFirst().getContent().getFirst()).getComponent().getHeader().getCells();
        assertThat(((BaseColumn) columns.getFirst()).getLabel(), is("id"));
        assertThat(((BaseColumn) columns.get(1)).getLabel(), is("name"));
    }

    private void checkDefaultPagingParams(Pagination pagination) {
        assertThat(pagination.getPrev(), is(false));
        assertThat(pagination.getNext(), is(false));
        assertThat(pagination.getShowCount(), is(ShowCountTypeEnum.ALWAYS));
        assertThat(pagination.getShowLast(), is(true));
        assertThat(pagination.getPrevLabel(), is(nullValue()));
        assertThat(pagination.getPrevIcon(), is("fa fa-angle-left"));
        assertThat(pagination.getNextLabel(), is(nullValue()));
        assertThat(pagination.getNextIcon(), is("fa fa-angle-right"));
        assertThat(pagination.getClassName(), is(nullValue()));
        assertThat(pagination.getStyle(), is(nullValue()));
        assertThat(pagination.getPlace(), is(PlaceEnum.BOTTOM_LEFT));
    }

    @Test
    void testColumnAttributes() {
        Table<?> table = (Table<?>) compile("net/n2oapp/framework/config/metadata/compile/widgets/testTable5ColumnsAttributesCompile.widget.xml")
                .get(new WidgetContext("testTable5ColumnsAttributesCompile"));

        assertThat(table.getComponent().getHeader().getCells().size(), is(3));

        BaseColumn column = (BaseColumn) table.getComponent().getHeader().getCells().getFirst();
        assertThat(column.getSrc(), is("MyTableHeader"));
        assertThat(column.getElementAttributes().get("alignment"), is(AlignmentEnum.RIGHT.getId()));
        assertThat(column.getElementAttributes().get("className"), is("my-table-header"));
        assertThat(((Map<String, String>) column.getElementAttributes().get("style")).get("color"), is("red"));

        column = (BaseColumn) table.getComponent().getHeader().getCells().get(1);
        assertThat(column.getSrc(), is("MyFilterHeader"));
        assertThat(column.getElementAttributes().get("alignment"), is(AlignmentEnum.LEFT.getId()));
        assertThat(column.getElementAttributes().get("className"), is("my-filter-header"));
        assertThat(((Map<String, String>) column.getElementAttributes().get("style")).get("color"), is("green"));

        column = (BaseColumn) table.getComponent().getHeader().getCells().get(2);
        assertThat(column.getSrc(), is("MyMultiHeader"));
        assertThat(column.getElementAttributes().get("alignment"), is(AlignmentEnum.CENTER.getId()));
        assertThat(column.getElementAttributes().get("className"), is("my-multi-header"));
        assertThat(((Map<String, String>) column.getElementAttributes().get("style")).get("color"), is("blue"));
        assertThat(column.getLabel(), is("Multi"));
    }

    @Test
    void testPassSortingToDatasource() {
        StandardPage page = (StandardPage) compile("net/n2oapp/framework/config/metadata/compile/widgets/testTable5PassSortingToDatasource.page.xml")
                .get(new PageContext("testTable5PassSortingToDatasource"));

        AbstractDatasource ds1 = page.getDatasources().get("testTable5PassSortingToDatasource_ds1");
        assertThat(ds1.getSorting().size(), is(2));
        assertThat(ds1.getSorting().get("name"), is("DESC"));
        assertThat(ds1.getSorting().get("orgName"), is("DESC"));

        AbstractDatasource inlineDatasource = page.getDatasources().get("testTable5PassSortingToDatasource_w2");
        assertThat(inlineDatasource.getSorting().size(), is(2));
        assertThat(inlineDatasource.getSorting().get("age"), is("ASC"));
        assertThat(inlineDatasource.getSorting().get("orgName"), is("ASC"));
    }

    @Test
    void testAlignment() {
        Table<?> table = (Table<?>) compile("net/n2oapp/framework/config/metadata/compile/widgets/testTable5Alignment.widget.xml")
                .get(new WidgetContext("testTable5Alignment"));

        BaseColumn baseColumn = (BaseColumn) table.getComponent().getHeader().getCells().getFirst();
        List<Cell> cells = table.getComponent().getBody().getCells();
        AbstractCell cell = (AbstractCell) cells.getFirst();
        checkColumnAlignment(baseColumn, "simple1", AlignmentEnum.LEFT);
        checkCellAlignment(cell, "simple1", AlignmentEnum.LEFT);

        baseColumn = (BaseColumn) table.getComponent().getHeader().getCells().get(1);
        cell = (AbstractCell) cells.get(1);
        checkColumnAlignment(baseColumn, "simple2", AlignmentEnum.CENTER);
        checkCellAlignment(cell, "simple2", AlignmentEnum.CENTER);

        baseColumn = (BaseColumn) table.getComponent().getHeader().getCells().get(2);
        cell = (AbstractCell) cells.get(2);
        checkColumnAlignment(baseColumn, "filter1", AlignmentEnum.RIGHT);
        checkCellAlignment(cell, "filter1", AlignmentEnum.CENTER);

        MultiColumn multiColumn = (MultiColumn) table.getComponent().getHeader().getCells().get(3);
        checkColumnAlignment(multiColumn, "multi1", AlignmentEnum.CENTER);

        multiColumn = (MultiColumn) table.getComponent().getHeader().getCells().get(4);
        checkColumnAlignment(multiColumn, "multi2", AlignmentEnum.RIGHT);

        baseColumn = multiColumn.getChildren().getFirst();
        cell = (AbstractCell) cells.get(3);
        checkColumnAlignment(baseColumn, "sub21", AlignmentEnum.CENTER);
        checkCellAlignment(cell, "sub21", AlignmentEnum.CENTER);

        multiColumn = (MultiColumn) table.getComponent().getHeader().getCells().get(5);
        checkColumnAlignment(multiColumn, "multi3", AlignmentEnum.RIGHT);

        baseColumn = multiColumn.getChildren().getFirst();
        cell = (AbstractCell) cells.get(4);
        checkColumnAlignment(baseColumn, "sub31", AlignmentEnum.LEFT);
        checkCellAlignment(cell, "sub31", AlignmentEnum.CENTER);

        baseColumn = multiColumn.getChildren().get(1);
        cell = (AbstractCell) cells.get(5);
        checkColumnAlignment(baseColumn, "sub32", AlignmentEnum.RIGHT);
        checkCellAlignment(cell, "sub32", AlignmentEnum.CENTER);

        baseColumn = multiColumn.getChildren().get(2);
        cell = (AbstractCell) cells.get(6);
        checkColumnAlignment(baseColumn, "sub33", AlignmentEnum.LEFT);
        checkCellAlignment(cell, "sub33", AlignmentEnum.RIGHT);
    }

    private static void checkColumnAlignment(BaseColumn baseColumn, String label, AlignmentEnum alignmentEnum) {
        assertThat(baseColumn.getLabel(), is(label));
        assertThat(baseColumn.getElementAttributes().get("alignment"), is(alignmentEnum.getId()));
    }

    private static void checkCellAlignment(AbstractCell cell, String id, AlignmentEnum alignmentEnum) {
        assertThat(cell.getId(), is(id));
        assertThat(cell.getElementAttributes().get("alignment"), is(alignmentEnum.getId()));
    }

    @Test
    void testBlackResetList() {
        Table<?> table = (Table<?>) compile("net/n2oapp/framework/config/metadata/compile/widgets/testBlackResetList.widget.xml")
                .get(new WidgetContext("testBlackResetList"));

        assertThat(table.getFilter().getBlackResetList().getFirst(), is("urgently"));
    }

    @Test
    void testSortingFieldId() {
        N2oException exception = assertThrows(N2oException.class,
                () -> compile("net/n2oapp/framework/config/metadata/compile/widgets/testSortingFieldId.widget.xml")
                        .get(new WidgetContext("testSortingFieldId")));
        assertEquals("В колонке \"<column>\" c 'id=name' задан атрибут 'sorting-direction', но не указано поле сортировки. Задайте 'sorting-field-id' или 'text-field-id'", exception.getMessage());
    }

    @Test
    void testPaginationRoutable() {
        SimplePage page = (SimplePage) compile("net/n2oapp/framework/config/metadata/compile/widgets/testRoutable.page.xml")
                .get(new PageContext("testRoutable"));
        PageRoutes routes = page.getRoutes();
        assertTrue(routes.getQueryMapping().containsKey("page"));
        assertTrue(routes.getQueryMapping().containsKey("size"));
        assertEquals("n2o/api/datasource/mapParam", routes.getQueryMapping().get("page").getOnGet().getType());
        assertEquals("testRoutable_table", ((RoutablePayload) routes.getQueryMapping().get("page").getOnGet().getPayload()).getId());
        assertEquals(":page", ((RoutablePayload) routes.getQueryMapping().get("page").getOnGet().getPayload()).getParams().get("paging.page"));
        assertFalse(((RoutablePayload) routes.getQueryMapping().get("page").getOnGet().getPayload()).getParams().containsKey("paging.size"));
        assertEquals("datasource.testRoutable_table.paging.page", (routes.getQueryMapping().get("page").getOnSet().getLink()));
        assertEquals("n2o/api/datasource/mapParam", routes.getQueryMapping().get("size").getOnGet().getType());
        assertEquals("testRoutable_table", ((RoutablePayload) routes.getQueryMapping().get("size").getOnGet().getPayload()).getId());
        assertEquals(":size", ((RoutablePayload) routes.getQueryMapping().get("size").getOnGet().getPayload()).getParams().get("paging.size"));
        assertFalse(((RoutablePayload) routes.getQueryMapping().get("size").getOnGet().getPayload()).getParams().containsKey("paging.page"));
        assertEquals("datasource.testRoutable_table.paging.size", (routes.getQueryMapping().get("size").getOnSet().getLink()));
    }

    @Test
    void testPaginationRoutableManyWidgets() {
        StandardPage page = (StandardPage) compile("net/n2oapp/framework/config/metadata/compile/widgets/testRoutableManyWidgets.page.xml")
                .get(new PageContext("testRoutableManyWidgets"));
        PageRoutes routes = page.getRoutes();
        assertFalse(routes.getQueryMapping().containsKey("page"));
        assertFalse(routes.getQueryMapping().containsKey("size"));
        assertTrue(routes.getQueryMapping().containsKey("table_page"));
        assertTrue(routes.getQueryMapping().containsKey("table_size"));
        assertEquals("n2o/api/datasource/mapParam", routes.getQueryMapping().get("table_page").getOnGet().getType());
        RoutablePayload routablePayload = (RoutablePayload) routes.getQueryMapping().get("table_page").getOnGet().getPayload();
        assertEquals("testRoutableManyWidgets_ds1", routablePayload.getId());
        assertEquals(":table_page", routablePayload.getParams().get("paging.page"));
        assertFalse(routablePayload.getParams().containsKey("paging.size"));
        assertEquals("datasource.testRoutableManyWidgets_ds1.paging.page", (routes.getQueryMapping().get("table_page").getOnSet().getLink()));
        assertEquals("n2o/api/datasource/mapParam", routes.getQueryMapping().get("table_size").getOnGet().getType());
        assertEquals("testRoutableManyWidgets_ds1", ((RoutablePayload) routes.getQueryMapping().get("table_size").getOnGet().getPayload()).getId());
        assertEquals(":table_size", ((RoutablePayload) routes.getQueryMapping().get("table_size").getOnGet().getPayload()).getParams().get("paging.size"));
        assertFalse(((RoutablePayload) routes.getQueryMapping().get("table_size").getOnGet().getPayload()).getParams().containsKey("paging.page"));
        assertEquals("datasource.testRoutableManyWidgets_ds1.paging.size", (routes.getQueryMapping().get("table_size").getOnSet().getLink()));
    }

    @Test
    void testActionsCompiler() {
        SimplePage page = (SimplePage) compile("net/n2oapp/framework/config/metadata/compile/widgets/testActionsCompiler.page.xml")
                .get(new PageContext("testActionsCompiler"));
        TableWidgetComponent.BodyRow row = ((Table<?>) page.getWidget()).getComponent().getBody().getRow();
        assertNotNull(row.getClick().getAction());
    }
}
