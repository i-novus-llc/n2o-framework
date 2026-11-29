package net.n2oapp.framework.autotest.control;

import net.n2oapp.framework.autotest.api.collection.Fields;
import net.n2oapp.framework.autotest.api.component.DropDown;
import net.n2oapp.framework.autotest.api.component.control.Select;
import net.n2oapp.framework.autotest.api.component.fieldset.SimpleFieldSet;
import net.n2oapp.framework.autotest.api.component.page.SimplePage;
import net.n2oapp.framework.autotest.api.component.widget.form.FormWidget;
import net.n2oapp.framework.autotest.run.AutoTestBase;
import net.n2oapp.framework.config.N2oApplicationBuilder;
import net.n2oapp.framework.config.metadata.pack.*;
import net.n2oapp.framework.config.selective.CompileInfo;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Автотест компонента выбора из выпадающего списка
 */
class SelectAT extends AutoTestBase {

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
        builder.packs(new N2oPagesPack(), new N2oApplicationPack(), new N2oWidgetsPack(),
                new N2oFieldSetsPack(), new N2oControlsPack(), new N2oAllDataPack());
    }

    @Test
    void testSelect() {
        builder.sources(new CompileInfo("net/n2oapp/framework/autotest/control/select/simple/index.page.xml"));
        SimplePage page = open(SimplePage.class);
        page.shouldExists();

        Fields fields = page.widget(FormWidget.class).fields();
        Select input = fields.field("Select1").control(Select.class);
        input.shouldExists();

        // close popup by icon
        input.openPopup();
        input.shouldBeOpened();
        input.closePopup();
        input.shouldBeClosed();

        // close popup by click on input area
        input.click();
        input.shouldBeOpened();
        input.click();
        input.shouldBeClosed();

        input.openPopup();
        DropDown dropdown = input.dropdown();
        dropdown.shouldHaveOptions(new String[]{"One", "Two", "Three"});
        input.shouldBeEmpty();
        dropdown.selectItem(1);
        input.shouldSelected("Two");
        // Выбранная строка в выпадающем списке не должна быть кликабельной
        input.openPopup();
        input.dropdown().item(1).shouldBeSelected();
        input.dropdown().item(1).shouldBeDisabled();

        input.shouldBeCleanable();
        input.clear();
        input.shouldBeEmpty();

        Select input2 = fields.field("Select2").control(Select.class);
        input2.shouldExists();

        input2.openPopup();
        DropDown dropdown2 = input2.dropdown();
        dropdown2.selectItem(1);
        input2.shouldNotBeCleanable();
        // Выбранная строка в выпадающем списке не должна быть кликабельной
        input2.openPopup();
        dropdown2.item(1).shouldBeSelected();
        dropdown2.item(1).shouldBeDisabled();
        input2.closePopup();

        // close popup by click on outside area
        input2.click();
        input2.shouldBeOpened();
        input.click();
        input2.shouldBeClosed();
    }

    @Test
    void testCheckboxesType() {
        builder.sources(new CompileInfo("net/n2oapp/framework/autotest/control/select/checkboxes/index.page.xml"));
        SimplePage page = open(SimplePage.class);
        page.shouldExists();

        Select input = page.widget(FormWidget.class).fields().field("Select1")
                .control(Select.class);
        input.shouldExists();

        input.shouldBeEmpty();
        input.openPopup();
        DropDown dropdown = input.dropdown();
        dropdown.shouldHaveOptions(new String[]{"One", "Two", "Three"});

        dropdown.selectMulti(0);
        dropdown.shouldBeChecked(0);
        dropdown.item(0).shouldBeEnabled();
        input.shouldSelected("Выбрано: 1");

        dropdown.selectMulti(1, 2);
        dropdown.shouldBeChecked(0, 1, 2);
        dropdown.item(0).shouldBeEnabled();
        dropdown.item(1).shouldBeEnabled();
        dropdown.item(2).shouldBeEnabled();
        input.shouldSelected("Выбрано: 3");

        input.clear();
        dropdown.shouldNotBeChecked(0, 1, 2);
        input.shouldBeEmpty();
    }

    @Test
    void testSelectFormat() {
        builder.sources(new CompileInfo("net/n2oapp/framework/autotest/control/select/format/index.page.xml"));
        SimplePage page = open(SimplePage.class);
        page.shouldExists();

        Select input = page.widget(FormWidget.class).fields().field("Select1")
                .control(Select.class);
        input.shouldExists();

        input.shouldBeEmpty();
        input.openPopup();
        DropDown dropdown = input.dropdown();
        dropdown.shouldHaveOptions(new String[]{"One", "Two", "Three", "Four", "Five"});
        dropdown.selectMulti(0);
        dropdown.shouldBeChecked(0);
        input.shouldSelected("1 объект");
        dropdown.selectMulti(1);
        dropdown.shouldBeChecked(0, 1);
        input.shouldSelected("2 объекта");
        dropdown.selectMulti(2, 3, 4);
        dropdown.shouldBeChecked(0, 1, 2, 3, 4);
        input.shouldSelected("5 объектов");
        input.clear();
        dropdown.shouldNotBeChecked(0, 1, 2, 3, 4);
        input.shouldBeEmpty();


        input = page.widget(FormWidget.class).fields().field("Select2")
                .control(Select.class);
        input.shouldExists();

        input.shouldBeEmpty();
        input.openPopup();
        dropdown = input.dropdown();
        dropdown.shouldBeVisible();
        dropdown.selectMulti(0);
        input.shouldSelected("Объектов 1 шт");
        dropdown.selectMulti(1);
        input.shouldSelected("Объектов 2 шт");
        dropdown.selectMulti(2, 3, 4);
        input.shouldSelected("Объектов 5 шт");
        input.clear();
        input.shouldBeEmpty();
    }

    @Test
    void testReadFromQuery() {
        setResourcePath("net/n2oapp/framework/autotest/control/select/query");
        builder.sources(new CompileInfo("net/n2oapp/framework/autotest/control/select/query/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/control/select/query/test.query.xml"));
        SimplePage page = open(SimplePage.class);
        page.shouldExists();

        Select input = page.widget(FormWidget.class).fields().field("Select1")
                .control(Select.class);
        input.shouldExists();

        input.shouldBeEmpty();
        input.openPopup();
        DropDown dropdown = input.dropdown();
        dropdown.shouldHaveOptions(new String[]{"name1", "name2", "name3"});
        input.openPopup();
        dropdown.item("name1").shouldHaveDescription("desc1");
        input.openPopup();
        dropdown.item("name3").shouldHaveDescription("desc3");
        dropdown.selectItem(1);
        input.shouldSelected("name2");
        input.clear();
        input.shouldBeEmpty();
        // сворачиваем popup, чтобы не накладывался на нижний контрол
        input.closePopup();


        Select input2 = page.widget(FormWidget.class).fields().field("Select2")
                .control(Select.class);
        input2.shouldExists();

        input2.shouldBeEmpty();
        input2.openPopup();
        DropDown dropdown2 = input2.dropdown();
        dropdown2.shouldHaveOptions(new String[]{"name1", "name2", "name3"});
        input2.openPopup();
        dropdown2.item("name1").shouldHaveDescription("desc1");
        input2.openPopup();
        dropdown2.item("name3").shouldHaveDescription("desc3");
        dropdown2.selectMulti(1, 2);
        dropdown2.shouldBeChecked(1, 2);
        input2.shouldSelected("Выбрано: 2");
        input2.clear();
        input2.shouldBeEmpty();

        Select input3 = page.widget(FormWidget.class).fields().field("Select3").control(Select.class);
        input3.shouldExists();

        input3.shouldBeEmpty();
        input3.openPopup();
        dropdown = input3.dropdown();
        dropdown.selectItem(1);
        input3.shouldHaveValue("desc2");
        input3.openPopup();
        dropdown.selectItem(2);
        input3.shouldHaveValue("desc3");
    }

    @Test
    void testEnabledFieldId() {
        setResourcePath("net/n2oapp/framework/autotest/control/select/enabled_field_id");
        builder.sources(new CompileInfo("net/n2oapp/framework/autotest/control/select/enabled_field_id/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/control/select/enabled_field_id/test.query.xml"));

        SimplePage page = open(SimplePage.class);
        page.shouldExists();

        Select single = page.widget(FormWidget.class).fieldsets().fieldset(0, SimpleFieldSet.class).fields().field("single").control(Select.class);
        Select checkboxes = page.widget(FormWidget.class).fieldsets().fieldset(0, SimpleFieldSet.class).fields().field("checkboxes").control(Select.class);
        checkEnabledFieldID(single);
        single.shouldSelected("name1");
        checkEnabledFieldID(checkboxes);
        checkboxes.shouldSelected(1);

        Select select = page.widget(FormWidget.class).fieldsets().fieldset(0, SimpleFieldSet.class).fields().field("checkboxesWithDefault").control(Select.class);
        select.shouldSelected("Объектов 2 шт");
        select.openPopup();
        select.dropdown().item(0).shouldBeEnabled();
        select.dropdown().item(0).shouldBeChecked();
        select.dropdown().item(1).shouldBeDisabled();
        select.dropdown().item(1).shouldBeChecked();
        select.dropdown().item(2).shouldBeDisabled();
        select.dropdown().item(2).shouldNotBeChecked();
        select.shouldBeCleanable();
        select.clear();
        select.shouldSelected("Объектов 1 шт");
        select.shouldBeOpened();
        select.dropdown().shouldBeVisible();
        select.dropdown().item(0).shouldBeEnabled();
        select.dropdown().item(0).shouldNotBeChecked();
        select.dropdown().item(1).shouldBeDisabled();
        select.dropdown().item(1).shouldBeChecked();
        select.dropdown().item(2).shouldBeDisabled();
        select.dropdown().item(2).shouldNotBeChecked();

    }

    private void checkEnabledFieldID(Select select) {
        select.openPopup();
        select.dropdown().item(0).shouldBeEnabled();
        select.dropdown().item(1).shouldBeDisabled();
        select.dropdown().item(2).shouldBeDisabled();
        select.dropdown().selectItem(0);
    }
}
