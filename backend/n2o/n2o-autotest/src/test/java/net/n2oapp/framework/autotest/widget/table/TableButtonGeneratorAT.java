package net.n2oapp.framework.autotest.widget.table;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import net.n2oapp.framework.autotest.N2oSelenide;
import net.n2oapp.framework.autotest.api.collection.Toolbar;
import net.n2oapp.framework.autotest.api.component.Tooltip;
import net.n2oapp.framework.autotest.api.component.button.Button;
import net.n2oapp.framework.autotest.api.component.button.DropdownButton;
import net.n2oapp.framework.autotest.api.component.button.StandardButton;
import net.n2oapp.framework.autotest.api.component.control.InputText;
import net.n2oapp.framework.autotest.api.component.control.RadioGroup;
import net.n2oapp.framework.autotest.api.component.control.Select;
import net.n2oapp.framework.autotest.api.component.modal.Modal;
import net.n2oapp.framework.autotest.api.component.page.SimplePage;
import net.n2oapp.framework.autotest.api.component.page.StandardPage;
import net.n2oapp.framework.autotest.api.component.region.FlexRowRegion;
import net.n2oapp.framework.autotest.api.component.region.SimpleRegion;
import net.n2oapp.framework.autotest.api.component.widget.form.FormWidget;
import net.n2oapp.framework.autotest.api.component.widget.table.TableWidget;
import net.n2oapp.framework.autotest.impl.component.button.N2oButton;
import net.n2oapp.framework.autotest.impl.component.button.N2oDropdownButton;
import net.n2oapp.framework.autotest.impl.component.button.N2oStandardButton;
import net.n2oapp.framework.autotest.impl.component.fieldset.N2oSimpleFieldSet;
import net.n2oapp.framework.autotest.run.AutoTestBase;
import net.n2oapp.framework.config.N2oApplicationBuilder;
import net.n2oapp.framework.config.metadata.pack.N2oAllDataPack;
import net.n2oapp.framework.config.metadata.pack.N2oAllPagesPack;
import net.n2oapp.framework.config.metadata.pack.N2oApplicationPack;
import net.n2oapp.framework.config.selective.CompileInfo;
import net.n2oapp.framework.config.test.SimplePropertyResolver;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WindowType;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static com.codeborne.selenide.DownloadOptions.using;
import static com.codeborne.selenide.FileDownloadMode.FOLDER;
import static com.codeborne.selenide.files.FileFilters.withExtension;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class TableButtonGeneratorAT extends AutoTestBase {

    private TableWidget table;
    private Toolbar toolbar;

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
        builder.packs(
                new N2oApplicationPack(),
                new N2oAllPagesPack(),
                new N2oAllDataPack()
        );

        setResourcePath("net/n2oapp/framework/autotest/widget/table/button_generator/simple");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/simple/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/simple/data.query.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/simple/data.object.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/simple/exportModal.page.xml")
        );
    }

    @Test
    void testFilters() {
        openPage();

        table.columns().rows().shouldHaveSize(5);

        InputText inputName = table.filters().fields().field("Наименование").control(InputText.class);
        InputText inputRegion = table.filters().fields().field("Регион").control(InputText.class);
        Button search = table.filters().toolbar().button(SEARCH_BUTTON_LABEL);
        Button reset = table.filters().toolbar().button(CLEAR_BUTTON_LABEL);

        inputName.shouldBeVisible();
        inputRegion.shouldBeVisible();
        search.shouldBeVisible();
        reset.shouldBeVisible();

        N2oStandardButton filterButton = toolbar.button(0, N2oStandardButton.class);
        filterButton.shouldHaveIcon("fa fa-filter");

        filterButton.hover();
        Tooltip tooltip = filterButton.tooltip();
        tooltip.shouldHaveText(new String[]{"Фильтры"});

        filterButton.click();
        inputName.shouldBeHidden();
        inputRegion.shouldBeHidden();
        search.shouldBeHidden();
        reset.shouldBeHidden();

        filterButton.click();
        inputName.shouldBeVisible();
        inputRegion.shouldBeVisible();
        search.shouldBeVisible();
        reset.shouldBeVisible();

        inputName.setValue("ТМК");
        search.click();

        N2oDropdownButton button = toolbar.button(1, N2oDropdownButton.class);
        button.click();
        button.menuItem("Наименование").click();

        table.columns().rows().row(0).cell(2).shouldHaveText("ТМК");
        filterButton.click();
        inputName.shouldBeHidden();
        inputRegion.shouldBeHidden();
        search.shouldBeHidden();
        reset.shouldBeHidden();
        table.columns().rows().shouldHaveSize(1);

        filterButton.click();
        inputName.shouldHaveValue("ТМК");
        table.columns().rows().shouldHaveSize(1);
    }

    @Test
    void testColumns() {
        openPage();

        checkTableHeadersShouldHaveTitles(new String[]{"Идентификатор", "Идентификатор ИПС", "Регион"}, 3);

        N2oDropdownButton button = toolbar.button(1, N2oDropdownButton.class);
        button.shouldBeCollapsed();
        button.shouldHaveIcon("fa fa-table");

        button.hover();
        Tooltip tooltip = button.tooltip();
        tooltip.shouldHaveText(new String[]{"Скрытие столбцов"});

        button.click();
        checkInitials(button);

        button.menuItem("Наименование").shouldNotHaveIcon();
        button.menuItem("Наименование").click();
        checkTableHeadersShouldHaveTitles(new String[]{"Идентификатор", "Идентификатор ИПС", "Наименование", "Регион"}, 4);
        shouldBeChecked(button.menuItem("Наименование"));
        button.menuItem("Наименование").click();

        button.click();
        button.shouldBeCollapsed();
        checkTableHeadersShouldHaveTitles(new String[]{"Идентификатор", "Идентификатор ИПС", "Регион"}, 3);

        button.click();
        checkInitials(button);
        button.menuItem("Идентификатор").shouldBeDisabled();
        shouldBeChecked(button.menuItem("Идентификатор"));
        checkTableHeadersShouldHaveTitles(new String[]{"Идентификатор", "Идентификатор ИПС", "Регион"}, 3);

        button.menuItem("Идентификатор ИПС").click();
        button.menuItem("Регион").click();
        shouldBeChecked(button.menuItem("Идентификатор"));
        shouldNotBeChecked(button.menuItem("Идентификатор ИПС"));
        shouldNotBeChecked(button.menuItem("Наименование"));
        shouldNotBeChecked(button.menuItem("Регион"));
        checkTableHeadersShouldHaveTitles(new String[]{"Идентификатор"}, 1);

        button.menuItem("Наименование").click();
        shouldBeChecked(button.menuItem("Наименование"));
        table.columns().headers().shouldHaveSize(2);

        button.menuItem("Идентификатор ИПС").click();
        shouldBeChecked(button.menuItem("Идентификатор ИПС"));
        checkTableHeadersShouldHaveTitles(new String[]{"Идентификатор", "Идентификатор ИПС", "Наименование"}, 3);

        button.menuItem("Регион").click();
        shouldBeChecked(button.menuItem("Регион"));
        checkTableHeadersShouldHaveTitles(new String[]{"Идентификатор", "Идентификатор ИПС", "Наименование", "Регион"}, 4);
    }

    private void checkInitials(N2oDropdownButton button) {
        button.shouldBeExpanded();
        button.shouldHaveItems(4);
        shouldBeChecked(button.menuItem("Идентификатор"));
        shouldBeChecked(button.menuItem("Идентификатор ИПС"));
        shouldNotBeChecked(button.menuItem("Наименование"));
        shouldBeChecked(button.menuItem("Регион"));
    }

    private void checkTableHeadersShouldHaveTitles(String[] titles, int size) {
        table.columns().headers().shouldHaveSize(size);
        for (int i = 0; i < titles.length; i++) {
            table.columns().headers().header(i).shouldHaveTitle(titles[i]);
        }
        table.paging().shouldExists();
    }

    /**
     * Проверка заголовков колонок и настройки видимости колонок:
     * - при отсутствии icon и label
     * - только с icon
     * - только с label
     * - и с icon и с label
     */
    @Test
    void testHeadersAndColumnsSettings() {
        setResourcePath("net/n2oapp/framework/autotest/widget/table/button_generator/check_headers");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/check_headers/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/check_headers/data.query.xml")
        );
        openPage();

        table.columns().headers().shouldHaveSize(4);
        table.columns().headers().header(0).shouldNotHaveTitle();
        table.columns().headers().header(0).shouldHaveIcon("fa-plus");
        table.columns().headers().header(1).shouldNotHaveTitle();
        table.columns().headers().header(1).shouldNotHaveIcon();
        table.columns().headers().header(2).shouldHaveTitle("Наименование");
        table.columns().headers().header(2).shouldHaveIcon("fa-pencil");
        table.columns().headers().header(3).shouldHaveTitle("Регион");
        table.columns().headers().header(1).shouldNotHaveIcon();

        N2oDropdownButton button = toolbar.button(0, N2oDropdownButton.class);
        button.shouldBeCollapsed();
        button.shouldHaveIcon("fa fa-table");
        button.click();
        button.shouldBeExpanded();
        button.shouldHaveItems(4);
        //клики необходимы, так как у кнопки две иконки в разных <i> элементах
        button.menuItem(0).click();
        button.menuItem(0).shouldHaveIcon("fa fa-plus");
        button.menuItem(1).shouldHaveLabel("id_ips");
        button.menuItem(2).click();
        button.menuItem(2).shouldHaveIcon("fa fa-pencil");
        button.menuItem(2).shouldHaveLabel("Наименование");
        button.menuItem(3).shouldHaveLabel("Регион");
    }

    @Test
    void columnsVisibilityTest() {
        setResourcePath("net/n2oapp/framework/autotest/widget/table/button_generator/columns");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/columns/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/columns/data.query.xml")
        );

        openPage();

        InputText inpFolderType = table.filters().fields().field("folderType").control(InputText.class);
        DropdownButton button = toolbar.button(0, N2oDropdownButton.class);

        checkInitialState(button);

        inpFolderType.setValue("1");
        inpFolderType.shouldHaveValue("1");
        table.columns().headers().shouldHaveSize(2);
        table.columns().headers().header(0).shouldHaveTitle("ID");
        table.columns().headers().header(1).shouldHaveTitle("Тип");
        button.click();
        button.shouldBeExpanded();
        button.shouldHaveItems(2);
        button.menuItem("ID").shouldExists();
        button.menuItem("Тип").shouldExists();

        button.menuItem("Тип").click();
        button.menuItem("Тип").shouldExists();
        table.columns().headers().shouldHaveSize(1);
        table.columns().headers().header(0).shouldHaveTitle("ID");

        button.menuItem("Тип").click();
        table.columns().headers().shouldHaveSize(2);
        table.columns().headers().header(0).shouldHaveTitle("ID");
        table.columns().headers().header(1).shouldHaveTitle("Тип");

        inpFolderType.clear();
        checkInitialState(button);
    }

    private void checkInitialState(DropdownButton button) {
        table.columns().headers().shouldHaveSize(1);
        table.columns().headers().header(0).shouldHaveTitle("ID");
        button.shouldBeCollapsed();
        button.click();
        button.shouldBeExpanded();
        button.shouldHaveItems(1);
        button.menuItem("ID").shouldExists();
    }

    @Test
    void testRefresh() {
        openPage();
        N2oDropdownButton button = toolbar.button(1, N2oDropdownButton.class);
        button.click();
        button.menuItem("Наименование").click();

        Button create = table.toolbar().topLeft().button("Создать");
        Button delete = table.toolbar().topLeft().button("Удалить");
        Button refresh = table.toolbar().topRight().button(2, N2oStandardButton.class);

        refresh.hover();
        Tooltip tooltip = refresh.tooltip();
        tooltip.shouldHaveText(new String[]{"Обновить"});

        table.columns().rows().row(0).cell(2).shouldHaveText("РМИС Республика Адыгея(СТП)");
        create.click();
        table.columns().rows().row(0).cell(2).shouldHaveText("РМИС Республика Адыгея(СТП)");
        refresh.click();
        table.columns().rows().row(0).cell(2).shouldHaveText("test");

        delete.click();
        table.columns().rows().row(0).cell(2).shouldHaveText("test");
        table.columns().rows().shouldHaveSize(5);
        refresh.click();
        table.columns().rows().shouldHaveSize(5);
        table.columns().rows().row(0).cell(2).shouldHaveText("РМИС Республика Адыгея(СТП)");
    }

    @Test
    void testResize() {
        setResourcePath("net/n2oapp/framework/autotest/widget/table/button_generator/resize");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/resize/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/resize/data.query.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/resize/data.object.xml")
        );
        openPage();

        N2oDropdownButton resize = table.toolbar().topRight().button(3, N2oDropdownButton.class);
        table.columns().rows().shouldHaveSize(25);
        table.paging().lastShouldHavePage("3");

        resize.hover();
        Tooltip tooltip = resize.tooltip();
        tooltip.shouldHaveText(new String[]{"Количество записей"});

        resize.click();
        checkInitialState(resize);

        resize.menuItem("5").click();
        table.columns().rows().shouldHaveSize(5);
        table.paging().lastShouldHavePage("12");
        resize.menuItem("5").shouldHaveIcon("fa fa-check");
        resize.menuItem("10").shouldNotHaveIcon();
        resize.menuItem("20").shouldNotHaveIcon();
        resize.menuItem("51").shouldNotHaveIcon();

        resize.menuItem("10").click();
        resize.menuItem("5").shouldNotHaveIcon();
        resize.menuItem("10").shouldHaveIcon("fa fa-check");
        table.columns().rows().shouldHaveSize(10);
        table.paging().lastShouldHavePage("6");

        table.paging().selectPage("2");
        resize.shouldBeCollapsed();
        table.paging().lastShouldHavePage("6");
        table.columns().rows().shouldHaveSize(10);

        resize.click();
        resize.menuItem("20").click();
        resize.menuItem("10").shouldNotHaveIcon();
        resize.menuItem("20").shouldHaveIcon("fa fa-check");
        table.columns().rows().shouldHaveSize(20);
        table.paging().lastShouldHavePage("3");

        resize.menuItem("51").click();
        resize.menuItem("20").shouldNotHaveIcon();
        resize.menuItem("51").shouldHaveIcon("fa fa-check");
        table.columns().rows().shouldHaveSize(51);
        table.paging().lastShouldHavePage("2");

        table.paging().selectPage("2");
        resize.shouldBeCollapsed();
        table.paging().lastShouldHavePage("2");
        table.columns().rows().shouldHaveSize(9);

        table.paging().selectFirst();
        table.columns().rows().shouldHaveSize(51);

        Selenide.clearBrowserLocalStorage();
    }

    private static void checkInitialState(N2oDropdownButton resize) {
        resize.shouldHaveItems(5);
        resize.shouldBeExpanded();
        resize.menuItem("5").shouldNotHaveIcon();
        resize.menuItem("10").shouldNotHaveIcon();
        resize.menuItem("20").shouldNotHaveIcon();
        resize.menuItem("25").shouldHaveIcon("fa fa-check");
        resize.menuItem("51").shouldNotHaveIcon();
    }

    @Test
    void exportWithoutModalTest() {
        setResourcePath("net/n2oapp/framework/autotest/widget/table/button_generator/export_without_modal");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/export_without_modal/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/export_without_modal/data.query.xml")
        );

        openPage();
        N2oButton exportBtn = toolbar.button(0, N2oStandardButton.class);
        exportBtn.shouldExists();
        File file = exportBtn.element().download(
                using(FOLDER).withFilter(withExtension("csv"))
        );

        try (FileReader fileReader = new FileReader(file, StandardCharsets.UTF_8)) {
            char[] chars = new char[(int) file.length() - 1];
            fileReader.read(chars);

            String actual = new String(chars);
            String expected = """
                    "Идентификатор";"Идентификатор ИПС";"Наименование";"Регион"
                    1;"ey88ee-rugh34-asd4";"РМИС Республика Адыгея(СТП)";"Республика Адыгея"
                    2;"ey88ee-ruqah34-54eqw";"РМИС Республика Татарстан(тестовая для ПСИ)";"Республика Татарстан"
                    3;"ey88ea-ruaah34-54eqw";"ТМК";""
                    4;"ey88ee-asd52a-54eqw";"МИС +МЕД";"Республика Адыгея"
                    5;"ey88fe-asd52a-54eqb";"РМИС Комстромской области";"Комстромская область"
                    """;
            assertTrue(actual.contains(expected), "Экспортированное значение таблицы не соответствует ожидаемому");
        } catch (IOException e) {
            fail();
        }
    }

    @Test
    void exportWithFormatDataTest() {
        setResourcePath("net/n2oapp/framework/autotest/widget/table/button_generator/export_with_format_data");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/export_with_format_data/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/export_with_format_data/data.query.xml")
        );

        openPage();
        N2oButton exportBtn = toolbar.button(0, N2oStandardButton.class);
        exportBtn.shouldExists();
        File file = exportBtn.element().download(
                using(FOLDER).withFilter(withExtension("csv"))
        );

        try (FileReader fileReader = new FileReader(file, StandardCharsets.UTF_8)) {
            char[] chars = new char[(int) file.length() - 1];
            fileReader.read(chars);

            String actual = new String(chars);
            String expected = """
                    "Номер машины";"Марка / модель";"Дата регистрации";"Цена";"ФИО владельца";"Номер телефона владельца";"СНИЛС владельца"
                    1;"Toyota Camry";"15.05.2023";"2 500 000,00";"Иванов Иван Иванович";"'+7 (999) 123-45-67";"123-456-789 01"
                    2;"BMW X5";"20.11.2022";"5 800 000,00";"Петров Петр Петрович";"'+7 (916) 234-56-78";"234-567-890 12"
                    3;"Mercedes-Benz E-Class";"10.01.2024";"4 200 000,00";"Сидорова Анна Владимировна";"'+7 (903) 345-67-89";"345-678-901 23"
                    4;"Volkswagen Tiguan";"25.08.2021";"2 100 000,00";"Козлов Дмитрий Сергеевич";"'+7 (926) 456-78-90";"456-789-012 34"
                    5;"Audi A6";"05.03.2023";"3 900 000,00";"Новикова Елена Александровна";"'+7 (915) 567-89-01";"567-890-123 45"
                    """;
            assertTrue(actual.contains(expected), "Экспортированное значение таблицы не соответствует ожидаемому");
        } catch (IOException e) {
            fail();
        }
    }

    @Test
    void exportCurrentPageTest() {
        openPage();
        N2oDropdownButton button = toolbar.button(1, N2oDropdownButton.class);
        button.click();
        button.menuItem("Наименование").click();

        table.paging().selectPage("2");

        StandardButton exportBtn = table.toolbar().topRight().button(5, StandardButton.class);
        exportBtn.shouldBeVisible();

        exportBtn.hover();
        Tooltip tooltip = exportBtn.tooltip();
        tooltip.shouldHaveText(new String[]{"Экспортировать"});

        exportBtn.click();

        Modal modal = N2oSelenide.modal();
        StandardPage modalPage = modal.content(StandardPage.class);
        modalPage.shouldExists();

        FormWidget form = modalPage.regions().region(0, SimpleRegion.class).content().widget(0, FormWidget.class);

        Select format = form.fieldsets().fieldset(0, N2oSimpleFieldSet.class).fields().field("Формат").control(Select.class);
        format.openPopup();
        format.dropdown().shouldHaveOptions(2);
        format.dropdown().item(0).shouldHaveValue("CSV");
        format.dropdown().item(1).shouldHaveValue("XLSX");
        format.shouldHaveValue("CSV");

        Select charset = form.fieldsets().fieldset(0, N2oSimpleFieldSet.class).fields().field("Кодировка").control(Select.class);
        charset.openPopup();
        charset.dropdown().selectItemBy(Condition.text("UTF-8"));
        charset.shouldHaveValue("UTF-8");

        RadioGroup radioGroup = form.fieldsets().fieldset(0, N2oSimpleFieldSet.class).fields().field("Текущая страница").control(RadioGroup.class);
        radioGroup.check("Текущая страница");
        radioGroup.shouldBeChecked("Текущая страница");

        StandardButton download = modal.toolbar().bottomRight().button("Загрузить");
        download.shouldExists();
        StandardButton close = modal.toolbar().bottomRight().button("Закрыть");
        close.shouldExists();

        File file = download.element().download(
                using(FOLDER).withFilter(withExtension("csv"))
        );

        try (FileReader fileReader = new FileReader(file, StandardCharsets.UTF_8)) {
            char[] chars = new char[(int) file.length() - 1];
            fileReader.read(chars);

            String actual = new String(chars);
            String expected = """
                    "Идентификатор";"Идентификатор ИПС";"Наименование";"Регион"
                    6;"ey88ee-asd52a-89trd";"РМИС ХМАО-ЮГРЫ";"Ханты-Мансийский автономный округ - Югра"
                    7;"oi44ew-asd52a-54eqw";"РС ЕГИСЗ Тюменской области";"Тюменская область"
                    8;"ey88ee-mu67da-54eqw";"РМИАС Республика Башкортостан";"Республика Башкортостан"
                    9;"ey88ee-56fhha-8hhjaf";"Промед Республики Хокасия";"Республика Хокасия"
                    10;"asfa43-asd52a-asd4qd";"РИСЗ Республика Корелия";"Республика Корелия"
                    """;
            assertTrue(actual.contains(expected), "Экспортированное значение таблицы не соответствует ожидаемому");
        } catch (IOException e) {
            fail();
        }
    }

    @Test
    void exportAllTableTest() {
        openPage();
        N2oDropdownButton button = toolbar.button(1, N2oDropdownButton.class);
        button.click();
        button.menuItem("Наименование").click();

        StandardButton exportBtn = table.toolbar().topRight().button(5, StandardButton.class);
        exportBtn.shouldBeVisible();

        exportBtn.click();

        Modal modal = N2oSelenide.modal();
        StandardPage modalPage = modal.content(StandardPage.class);
        modalPage.shouldExists();

        FormWidget form = modalPage.regions().region(0, SimpleRegion.class).content().widget(0, FormWidget.class);

        Select format = form.fieldsets().fieldset(0, N2oSimpleFieldSet.class).fields().field("Формат").control(Select.class);
        format.openPopup();
        format.dropdown().shouldHaveOptions(2);
        format.dropdown().shouldHaveOptions(2);
        format.dropdown().item(0).shouldHaveValue("CSV");
        format.dropdown().item(1).shouldHaveValue("XLSX");
        format.shouldHaveValue("CSV");

        Select charset = form.fieldsets().fieldset(0, N2oSimpleFieldSet.class).fields().field("Кодировка").control(Select.class);
        charset.openPopup();
        charset.dropdown().selectItemBy(Condition.text("UTF-8"));
        charset.shouldHaveValue("UTF-8");

        RadioGroup radioGroup = form.fieldsets().fieldset(0, N2oSimpleFieldSet.class).fields().field("Текущая страница").control(RadioGroup.class);
        radioGroup.shouldBeChecked("Загрузить все (но не более 1000 записей)");

        StandardButton download = modal.toolbar().bottomRight().button("Загрузить");
        download.shouldExists();
        StandardButton close = modal.toolbar().bottomRight().button("Закрыть");
        close.shouldExists();

        File file = download.element().download(
                using(FOLDER).withFilter(withExtension("csv"))
        );

        try (FileReader fileReader = new FileReader(file, StandardCharsets.UTF_8)) {
            char[] chars = new char[(int) file.length() - 1];
            fileReader.read(chars);

            String actual = new String(chars);
            String expected = """
                    "Идентификатор";"Идентификатор ИПС";"Наименование";"Регион"
                    1;"ey88ee-rugh34-asd4";"РМИС Республика Адыгея(СТП)";"Республика Адыгея"
                    2;"ey88ee-ruqah34-54eqw";"РМИС Республика Татарстан(тестовая для ПСИ)";"Республика Татарстан"
                    3;"ey88ea-ruaah34-54eqw";"ТМК";""
                    4;"ey88ee-asd52a-54eqw";"МИС +МЕД";"Республика Адыгея"
                    5;"ey88fe-asd52a-54eqb";"РМИС Комстромской области";"Комстромская область"
                    6;"ey88ee-asd52a-89trd";"РМИС ХМАО-ЮГРЫ";"Ханты-Мансийский автономный округ - Югра"
                    7;"oi44ew-asd52a-54eqw";"РС ЕГИСЗ Тюменской области";"Тюменская область"
                    8;"ey88ee-mu67da-54eqw";"РМИАС Республика Башкортостан";"Республика Башкортостан"
                    9;"ey88ee-56fhha-8hhjaf";"Промед Республики Хокасия";"Республика Хокасия"
                    10;"asfa43-asd52a-asd4qd";"РИСЗ Республика Корелия";"Республика Корелия"
                    """;
            assertTrue(actual.contains(expected), "Экспортированное значение таблицы не соответствует ожидаемому");
        } catch (IOException e) {
            fail();
        }
    }

    @Test
    void testTabSync() {
        setResourcePath("net/n2oapp/framework/autotest/widget/table/button_generator/tab_sync");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/tab_sync/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/tab_sync/test.query.xml")
        );
        openPage();

        // Проверка начальных значений в первой вкладке и их изменение
        N2oDropdownButton columnsButton = toolbar.button(1, N2oDropdownButton.class);
        columnsButton.click();
        shouldBeChecked(columnsButton.menuItem("name"));
        shouldBeChecked(columnsButton.menuItem("date"));
        shouldBeChecked(columnsButton.menuItem("type"));
        columnsButton.menuItem("name").click();
        shouldNotBeChecked(columnsButton.menuItem("name"));

        table.shouldBeWordWrapped();
        N2oStandardButton wordWrapButton = toolbar.button(4, N2oStandardButton.class);
        wordWrapButton.click();
        table.shouldNotBeWordWrapped();

        N2oDropdownButton resizeButton = toolbar.button(3, N2oDropdownButton.class);
        resizeButton.click();
        resizeButton.menuItem("5").shouldNotHaveIcon();
        resizeButton.menuItem("10").shouldNotHaveIcon();
        resizeButton.menuItem("5").click();
        resizeButton.menuItem("5").shouldHaveIcon("fa fa-check");
        resizeButton.menuItem("10").shouldNotHaveIcon();

        checkSecondTab(columnsButton, wordWrapButton, resizeButton);
        checkFirstTab(columnsButton, resizeButton);

        Selenide.clearBrowserLocalStorage();
    }

    private void checkSecondTab(N2oDropdownButton columnsButton, N2oStandardButton wordWrapButton, N2oDropdownButton resizeButton) {
        // Перейти на дубль-вкладку браузера
        Selenide.switchTo().newWindow(WindowType.TAB);
        Selenide.open(getBaseUrl());

        // Проверка значений во второй вкладке и их изменение
        table.shouldExists();
        table.columns().rows().shouldHaveSize(5);
        columnsButton.click();
        shouldNotBeChecked(columnsButton.menuItem("name"));
        shouldBeChecked(columnsButton.menuItem("date"));
        shouldBeChecked(columnsButton.menuItem("type"));
        columnsButton.menuItem("name").click();
        columnsButton.menuItem("date").click();
        shouldBeChecked(columnsButton.menuItem("name"));
        shouldNotBeChecked(columnsButton.menuItem("date"));

        table.shouldNotBeWordWrapped();
        wordWrapButton.click();
        table.shouldBeWordWrapped();

        resizeButton.click();
        resizeButton.menuItem("5").shouldHaveIcon("fa fa-check");
        resizeButton.menuItem("10").shouldNotHaveIcon();
        resizeButton.menuItem("10").click();
        resizeButton.menuItem("5").shouldNotHaveIcon();
        resizeButton.menuItem("10").shouldHaveIcon("fa fa-check");
    }

    private void checkFirstTab(N2oDropdownButton columnsButton, N2oDropdownButton resizeButton) {
        // Закрыть дубль-вкладку и перейти на первую вкладку браузера
        Selenide.closeWindow();
        Selenide.switchTo().window(0);

        // Проверка значений в первой вкладке
        columnsButton.click();
        shouldBeChecked(columnsButton.menuItem("name"));
        shouldNotBeChecked(columnsButton.menuItem("date"));
        shouldBeChecked(columnsButton.menuItem("type"));

        table.shouldBeWordWrapped();

        resizeButton.click();
        resizeButton.menuItem("5").shouldNotHaveIcon();
        resizeButton.menuItem("10").shouldHaveIcon("fa fa-check");
    }

    @Test
    void testTabSyncDatasource() {
        setResourcePath("net/n2oapp/framework/autotest/widget/table/button_generator/tab_sync_datasource");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/tab_sync_datasource/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/tab_sync_datasource/table.widget.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/tab_sync_datasource/test.query.xml")
        );
        StandardPage page = open(StandardPage.class);
        page.shouldExists();

        TableWidget table1 = page.regions().region(0, FlexRowRegion.class).content().widget(0, TableWidget.class);
        TableWidget table2 = page.regions().region(0, FlexRowRegion.class).content().widget(1, TableWidget.class);
        TableWidget table3 = page.regions().region(0, FlexRowRegion.class).content().widget(2, TableWidget.class);
        N2oDropdownButton table1ResizeButton = table1.toolbar().topRight().button(0, N2oDropdownButton.class);
        N2oDropdownButton table2ResizeButton = table2.toolbar().topRight().button(0, N2oDropdownButton.class);
        N2oDropdownButton table3ResizeButton = table3.toolbar().topRight().button(0, N2oDropdownButton.class);

        setTableState(table1, table1ResizeButton);
        setTableState(table2, table2ResizeButton);
        setTableState(table3, table3ResizeButton);

        // Перейти на дубль-вкладку браузера
        Selenide.switchTo().newWindow(WindowType.TAB);
        Selenide.open(getBaseUrl());

        // Таблица1 - Синхронизировались page, size, sorting
        table1.columns().rows().shouldHaveSize(5);
        table1ResizeButton.click();
        table1ResizeButton.menuItem("5").shouldHaveIcon("fa fa-check");
        table1.paging().shouldHaveActivePage("2");
        table1.columns().headers().header(0).shouldBeSortedByAsc();

        // Таблица2 - Синхронизировался только page
        table2.columns().rows().shouldHaveSize(3);
        table2ResizeButton.click();
        table2ResizeButton.menuItem("3").shouldHaveIcon("fa fa-check");
        table2.paging().shouldHaveActivePage("2");
        table2.columns().headers().header(0).shouldNotBeSorted();

        // Таблица3 - Ничего не синхронизировалось
        table3.columns().rows().shouldHaveSize(3);
        table3ResizeButton.click();
        table3ResizeButton.menuItem("3").shouldHaveIcon("fa fa-check");
        table3.paging().shouldHaveActivePage("1");
        table3.columns().headers().header(0).shouldNotBeSorted();

        Selenide.clearBrowserLocalStorage();
    }

    private static void setTableState(TableWidget table, N2oDropdownButton tableResizeButton) {
        table.shouldExists();
        table.columns().rows().shouldHaveSize(3);
        tableResizeButton.click();
        tableResizeButton.menuItem("3").shouldHaveIcon("fa fa-check");
        tableResizeButton.menuItem("5").click();
        tableResizeButton.menuItem("5").shouldHaveIcon("fa fa-check");

        table.columns().headers().header(0).click();
        table.columns().headers().header(0).shouldBeSortedByAsc();

        table.paging().selectPage("2");
        table.paging().shouldHaveActivePage("2");
    }

    @Test
    void testResetSettings() {
        setResourcePath("net/n2oapp/framework/autotest/widget/table/button_generator/reset_settings");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/reset_settings/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/reset_settings/data.query.xml")
        );
        openPage();

        //проверить нач. значения для columns, resize, word-wrap

        N2oDropdownButton columnsButton = toolbar.button(1, N2oDropdownButton.class);
        columnsButton.click();
        shouldBeChecked(columnsButton.menuItem("Идентификатор ИПС"));
        shouldNotBeChecked(columnsButton.menuItem("Наименование"));
        shouldBeChecked(columnsButton.menuItem("Регион"));
        table.columns().headers().shouldHaveSize(3);
        table.columns().headers().header(1).shouldHaveTitle("Идентификатор ИПС");
        table.columns().headers().header(1).shouldBeSortedByAsc();

        N2oDropdownButton resizeButton = toolbar.button(3, N2oDropdownButton.class);
        resizeButton.click();
        resizeButton.menuItem("5").shouldHaveIcon("fa fa-check");
        resizeButton.menuItem("10").shouldNotHaveIcon();
        resizeButton.click();
        resizeButton.shouldBeCollapsed();
        table.columns().rows().shouldHaveSize(5);

        table.shouldBeWordWrapped();

        //задать новые значения
        table.columns().headers().header(1).click();
        table.columns().headers().header(1).shouldBeSortedByDesc();

        columnsButton.click();
        columnsButton.menuItem("Наименование").click();

        resizeButton.click();
        resizeButton.menuItem("10").click();

        N2oStandardButton wordWrapButton = toolbar.button(4, N2oStandardButton.class);

        wordWrapButton.hover();
        Tooltip tooltip = wordWrapButton.tooltip();
        tooltip.shouldHaveText(new String[]{"Перенос по словам"});

        wordWrapButton.click();
        table.shouldNotBeWordWrapped();

        //обновить страницу
        Selenide.refresh();

        //проверить значения

        columnsButton.click();
        shouldBeChecked(columnsButton.menuItem("Идентификатор ИПС"));
        shouldBeChecked(columnsButton.menuItem("Наименование"));
        shouldBeChecked(columnsButton.menuItem("Регион"));
        table.columns().headers().shouldHaveSize(4);

        resizeButton.click();
        resizeButton.menuItem("10").shouldHaveIcon("fa fa-check");
        resizeButton.menuItem("5").shouldNotHaveIcon();
        table.columns().rows().shouldHaveSize(10);

        table.shouldNotBeWordWrapped();

        //сбросить значения
        N2oStandardButton resetSettingsButton = toolbar.button(6, N2oStandardButton.class);

        resetSettingsButton.hover();
        tooltip = resetSettingsButton.tooltip();
        tooltip.shouldHaveText(new String[]{"Сброс к настройкам по умолчанию"});

        resetSettingsButton.click();

        //проверить значения
        checkValues(resizeButton, columnsButton);

        //обновить страницу
        Selenide.refresh();

        //проверить значения
        checkValues(resizeButton, columnsButton);
        Selenide.clearBrowserLocalStorage();
    }

    @Test
    void testColumnsTableSettings() {
        setResourcePath("net/n2oapp/framework/autotest/widget/table/button_generator/columns_table_settings");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/columns_table_settings/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/columns_table_settings/data.query.xml")
        );
        openPage();
        N2oDropdownButton columnsButton = table.toolbar().bottomLeft().button(0, N2oDropdownButton.class);

        checkItemsInitialState(columnsButton);

        // Выключаем multi3
        table.columns().headers().header(3).shouldHaveTitle("multi3");
        columnsButton.menuItem("multi3").click();
        shouldNotBeChecked(columnsButton.menuItem("multi3"));
        shouldNotBeChecked(columnsButton.menuItem("Адрес"));
        shouldNotBeChecked(columnsButton.menuItem("Телефон"));
        shouldNotBeChecked(columnsButton.menuItem("Email"));
        checkTableHeadersShouldHaveTitles(new String[]{"id", "multi1", "multi2", "dnd0", "dnd1"}, 12);

        // Включаем дочернюю колонку
        columnsButton.menuItem("Адрес").click();
        shouldNotBeChecked(columnsButton.menuItem("multi3"));
        shouldBeChecked(columnsButton.menuItem("Адрес"));
        shouldNotBeChecked(columnsButton.menuItem("Телефон"));
        shouldNotBeChecked(columnsButton.menuItem("Email"));
        checkTableHeadersShouldHaveTitles(new String[]{"id", "multi1", "multi2", "multi3", "dnd0", "dnd1"}, 14);

        // Включаем multi4
        columnsButton.menuItem("multi4").click();
        shouldBeChecked(columnsButton.menuItem("multi4"));
        shouldBeChecked(columnsButton.menuItem("Пол"));
        shouldBeChecked(columnsButton.menuItem("Дата"));
        checkTableHeadersShouldHaveTitles(new String[]{"id", "multi1", "multi2", "multi3", "multi4", "dnd0", "dnd1"}, 17);

        // Выключаем дочернюю колонку
        columnsButton.menuItem("Пол").click();
        shouldNotBeChecked(columnsButton.menuItem("multi4"));
        shouldNotBeChecked(columnsButton.menuItem("Пол"));
        shouldBeChecked(columnsButton.menuItem("Дата"));
        checkTableHeadersShouldHaveTitles(new String[]{"id", "multi1", "multi2", "multi3", "multi4", "dnd0", "dnd1"}, 16);

        // Выключаем dnd1
        columnsButton.menuItem("dnd1").click();
        shouldNotBeChecked(columnsButton.menuItem("dnd1"));
        checkTableHeadersShouldHaveTitles(new String[]{"id", "multi1", "multi2", "multi3", "multi4", "dnd0"}, 15);

        // Включаем dnd2
        columnsButton.menuItem("dnd2").click();
        shouldBeChecked(columnsButton.menuItem("dnd2"));
        checkTableHeadersShouldHaveTitles(new String[]{"id", "multi1", "multi2", "multi3", "multi4", "dnd0", "dnd2"}, 16);
    }

    private void checkItemsInitialState(N2oDropdownButton columnsButton) {
        // Проверка начального состояния колонок
        checkTableHeadersShouldHaveTitles(new String[]{"id", "multi1", "multi2", "multi3", "dnd0", "dnd1"}, 16);

        // Открываем настройки колонок
        columnsButton.shouldBeCollapsed();
        columnsButton.click();
        columnsButton.shouldBeExpanded();

        // Существующие элементы
        columnsButton.shouldHaveItems(20);
        columnsButton.menuItem("ID").shouldExists();

        columnsButton.menuItem("multi1").shouldExists();
        columnsButton.menuItem("Наименование").shouldExists();
        columnsButton.menuItem("Тип").shouldExists();

        columnsButton.menuItem("multi2").shouldExists();
        columnsButton.menuItem("Статус").shouldExists();
        columnsButton.menuItem("Регион").shouldExists();

        columnsButton.menuItem("nestedmulti").shouldExists();
        columnsButton.menuItem("Город").shouldExists();
        columnsButton.menuItem("Страна").shouldExists();

        columnsButton.menuItem("multi3").shouldExists();
        columnsButton.menuItem("Адрес").shouldExists();
        columnsButton.menuItem("Телефон").shouldExists();
        columnsButton.menuItem("Email").shouldExists();

        columnsButton.menuItem("multi4").shouldExists();
        columnsButton.menuItem("Пол").shouldExists();
        columnsButton.menuItem("Дата").shouldExists();

        columnsButton.menuItem("dnd0").shouldExists();
        columnsButton.menuItem("dnd1").shouldExists();
        columnsButton.menuItem("dnd2").shouldExists();

        // Видимые по умолчанию
        shouldBeChecked(columnsButton.menuItem("ID"));

        shouldBeChecked(columnsButton.menuItem("multi1"));
        shouldBeChecked(columnsButton.menuItem("Наименование"));
        shouldBeChecked(columnsButton.menuItem("Тип"));

        shouldBeChecked(columnsButton.menuItem("multi2"));
        shouldBeChecked(columnsButton.menuItem("Статус"));
        shouldBeChecked(columnsButton.menuItem("Регион"));

        shouldBeChecked(columnsButton.menuItem("nestedmulti"));
        shouldBeChecked(columnsButton.menuItem("Город"));
        shouldBeChecked(columnsButton.menuItem("Страна"));

        shouldBeChecked(columnsButton.menuItem("multi3"));
        shouldBeChecked(columnsButton.menuItem("Адрес"));
        shouldBeChecked(columnsButton.menuItem("Телефон"));
        shouldBeChecked(columnsButton.menuItem("Email"));

        shouldNotBeChecked(columnsButton.menuItem("multi4"));
        shouldNotBeChecked(columnsButton.menuItem("Пол"));
        shouldNotBeChecked(columnsButton.menuItem("Дата"));

        shouldBeChecked(columnsButton.menuItem("dnd0"));
        shouldBeChecked(columnsButton.menuItem("dnd1"));
        shouldNotBeChecked(columnsButton.menuItem("dnd2"));

        // Заблокированные
        columnsButton.menuItem("ID").shouldBeDisabled();

        columnsButton.menuItem("multi1").shouldBeDisabled();
        columnsButton.menuItem("Наименование").shouldBeDisabled();
        columnsButton.menuItem("Тип").shouldBeDisabled();

        columnsButton.menuItem("multi2").shouldBeDisabled();
        columnsButton.menuItem("Статус").shouldBeDisabled();
        columnsButton.menuItem("Регион").shouldBeDisabled();
        columnsButton.menuItem("nestedmulti").shouldBeDisabled();
        columnsButton.menuItem("Город").shouldBeDisabled();
        columnsButton.menuItem("Страна").shouldBeDisabled();

        columnsButton.menuItem("multi3").shouldBeEnabled();
        columnsButton.menuItem("Адрес").shouldBeEnabled();
        columnsButton.menuItem("Телефон").shouldBeEnabled();
        columnsButton.menuItem("Email").shouldBeEnabled();

        columnsButton.menuItem("multi4").shouldBeEnabled();
        columnsButton.menuItem("Пол").shouldBeEnabled();
        columnsButton.menuItem("Дата").shouldBeEnabled();

        columnsButton.menuItem("dnd0").shouldBeDisabled();
        columnsButton.menuItem("dnd1").shouldBeEnabled();
        columnsButton.menuItem("dnd2").shouldBeEnabled();

    }

    private void checkValues(N2oDropdownButton resizeButton, N2oDropdownButton columnsButton) {
        table.columns().headers().shouldHaveSize(3);
        table.columns().headers().header(1).shouldHaveTitle("Идентификатор ИПС");
        table.columns().headers().header(1).shouldBeSortedByAsc();
        columnsButton.click();
        shouldBeChecked(columnsButton.menuItem("Идентификатор ИПС"));
        shouldNotBeChecked(columnsButton.menuItem("Наименование"));
        shouldBeChecked(columnsButton.menuItem("Регион"));

        resizeButton.click();
        resizeButton.menuItem("5").shouldHaveIcon("fa fa-check");
        resizeButton.menuItem("10").shouldNotHaveIcon();
        table.columns().rows().shouldHaveSize(5);

        table.shouldBeWordWrapped();
    }

    private void openPage() {
        SimplePage page = open(SimplePage.class);
        page.shouldExists();
        table = page.widget(TableWidget.class);
        table.shouldExists();
        toolbar = table.toolbar().topRight();
    }

    /**
     * Проверка того, что колонка выбрана в настройках таблицы
     */
    private void shouldBeChecked(StandardButton button) {
        button.element().$(".custom-control-input.n2o-input[type='checkbox']").shouldBe(Condition.checked);
    }

    /**
     * Проверка того, что колонка не выбрана в настройках таблицы
     */
    private void shouldNotBeChecked(StandardButton button) {
        button.element().$(".custom-control-input.n2o-input[type='checkbox']").shouldNot(Condition.checked);
    }

    @Test
    void exportByExternalServiceTest() {
        setResourcePath("net/n2oapp/framework/autotest/widget/table/button_generator/export_external_service");
        ((SimplePropertyResolver) builder.getEnvironment().getSystemProperties())
                .setProperty("n2o.autotest.external.export.url", getBaseUrl() + "/external/export");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/export_external_service/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/export_external_service/data.query.xml")
        );

        // Проверка доступности ExternalExportController
        try {
            java.net.http.HttpClient client = java.net.http.HttpClient.newHttpClient();
            java.net.http.HttpRequest request = java.net.http.HttpRequest.newBuilder()
                    .uri(java.net.URI.create(getBaseUrl() + "/external/export/health"))
                    .GET()
                    .build();
            java.net.http.HttpResponse<String> response = client.send(request, java.net.http.HttpResponse.BodyHandlers.ofString());
            System.out.println("ExternalExportController health check: " + response.statusCode() + " - " + response.body());
        } catch (Exception e) {
            System.err.println("ExternalExportController is NOT available: " + e.getMessage());
        }

        openPage();
        N2oButton exportBtn = toolbar.button(0, N2oStandardButton.class);
        exportBtn.shouldExists();
        exportBtn.shouldBeEnabled();
        File file = exportBtn.element().download(
                using(FOLDER).withFilter(withExtension("csv"))
        );

        try (FileReader fileReader = new FileReader(file, StandardCharsets.UTF_8)) {
            char[] chars = new char[(int) file.length() - 1];
            fileReader.read(chars);

            String actual = new String(chars);
            String expected = """
                    "Идентификатор";"Идентификатор ИПС";"Наименование";"Регион"
                    "1";"ey88ee-rugh34-asd4";"РМИС Республика Адыгея(СТП)";"Республика Адыгея"
                    "2";"ey88ee-ruqah34-54eqw";"РМИС Республика Татарстан(тестовая для ПСИ)";"Республика Татарстан"
                    "3";"ey88ea-ruaah34-54eqw";"ТМК";""
                    "4";"ey88ee-asd52a-54eqw";"МИС +МЕД";"Республика Адыгея"
                    "5";"ey88fe-asd52a-54eqb";"РМИС Комстромской области";"Комстромская область"
                    """;
            assertTrue(actual.contains(expected), "Экспортированное значение таблицы через внешний сервис не соответствует ожидаемому");
        } catch (IOException e) {
            fail();
        }
    }

    @Test
    void exportByExternalServiceWithFilterTest() {
        setResourcePath("net/n2oapp/framework/autotest/widget/table/button_generator/export_external_service");
        ((SimplePropertyResolver) builder.getEnvironment().getSystemProperties())
                .setProperty("n2o.autotest.external.export.url", getBaseUrl() + "/external/export");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/export_external_service/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/export_external_service/data.query.xml")
        );

        openPage();

        // Устанавливаем фильтр
        InputText inputName = table.filters().fields().field("Наименование").control(InputText.class);
        inputName.setValue("ТМК");
        table.filters().toolbar().button(SEARCH_BUTTON_LABEL).click();
        table.columns().rows().shouldHaveSize(1);

        N2oButton exportBtn = toolbar.button(0, N2oStandardButton.class);
        exportBtn.shouldExists();
        File file = exportBtn.element().download(
                using(FOLDER).withFilter(withExtension("csv"))
        );

        try (FileReader fileReader = new FileReader(file, StandardCharsets.UTF_8)) {
            char[] chars = new char[(int) file.length() - 1];
            fileReader.read(chars);

            String actual = new String(chars);
            String expected = """
                    "Идентификатор";"Идентификатор ИПС";"Наименование";"Регион"
                    "3";"ey88ea-ruaah34-54eqw";"ТМК";""
                    """;
            assertTrue(actual.contains(expected), "Экспортированное значение таблицы с фильтром через внешний сервис не соответствует ожидаемому");
        } catch (IOException e) {
            fail();
        }
    }

    @Test
    void exportByExternalServiceWithRelativeUrlTest() {
        setResourcePath("net/n2oapp/framework/autotest/widget/table/button_generator/export_external_service_relative_url");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/export_external_service_relative_url/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/table/button_generator/export_external_service_relative_url/data.query.xml")
        );

        openPage();
        N2oButton exportBtn = toolbar.button(0, N2oStandardButton.class);
        exportBtn.shouldExists();
        exportBtn.shouldBeEnabled();
        File file = exportBtn.element().download(
                using(FOLDER).withFilter(withExtension("csv"))
        );

        try (FileReader fileReader = new FileReader(file, StandardCharsets.UTF_8)) {
            char[] chars = new char[(int) file.length() - 1];
            fileReader.read(chars);

            String actual = new String(chars);
            String expected = """
                    "Идентификатор";"Идентификатор ИПС";"Наименование";"Регион"
                    "1";"ey88ee-rugh34-asd4";"РМИС Республика Адыгея(СТП)";"Республика Адыгея"
                    "2";"ey88ee-ruqah34-54eqw";"РМИС Республика Татарстан(тестовая для ПСИ)";"Республика Татарстан"
                    "3";"ey88ea-ruaah34-54eqw";"ТМК";""
                    "4";"ey88ee-asd52a-54eqw";"МИС +МЕД";"Республика Адыгея"
                    "5";"ey88fe-asd52a-54eqb";"РМИС Комстромской области";"Комстромская область"
                    """;
            assertTrue(actual.contains(expected), "Экспортированное значение таблицы через внешний сервис с относительным URL не соответствует ожидаемому");
        } catch (IOException e) {
            fail();
        }
    }
}
