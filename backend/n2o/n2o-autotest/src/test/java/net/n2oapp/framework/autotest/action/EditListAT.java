package net.n2oapp.framework.autotest.action;

import net.n2oapp.framework.autotest.N2oSelenide;
import net.n2oapp.framework.autotest.api.component.button.Button;
import net.n2oapp.framework.autotest.api.component.cell.CheckboxCell;
import net.n2oapp.framework.autotest.api.component.cell.ToolbarCell;
import net.n2oapp.framework.autotest.api.component.control.InputSelect;
import net.n2oapp.framework.autotest.api.component.control.InputText;
import net.n2oapp.framework.autotest.api.component.field.ButtonField;
import net.n2oapp.framework.autotest.api.component.modal.Modal;
import net.n2oapp.framework.autotest.api.component.page.SimplePage;
import net.n2oapp.framework.autotest.api.component.page.StandardPage;
import net.n2oapp.framework.autotest.api.component.region.SimpleRegion;
import net.n2oapp.framework.autotest.api.component.widget.form.FormWidget;
import net.n2oapp.framework.autotest.api.component.widget.multi_form.MultiFormWidget;
import net.n2oapp.framework.autotest.api.component.widget.table.TableWidget;
import net.n2oapp.framework.autotest.run.AutoTestBase;
import net.n2oapp.framework.config.N2oApplicationBuilder;
import net.n2oapp.framework.config.metadata.pack.N2oAllDataPack;
import net.n2oapp.framework.config.metadata.pack.N2oAllPagesPack;
import net.n2oapp.framework.config.metadata.pack.N2oApplicationPack;
import net.n2oapp.framework.config.selective.CompileInfo;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Автотест для действия редактирования записи списка
 */
class EditListAT extends AutoTestBase {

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
        builder.packs(new N2oAllPagesPack(), new N2oApplicationPack(), new N2oAllDataPack());
    }

    @Test
    void testCopyToEmptyModel() {
        setResourcePath("net/n2oapp/framework/autotest/action/edit_list/copy_to_empty");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/action/edit_list/copy_to_empty/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/action/edit_list/copy_to_empty/data.query.xml")
        );

        StandardPage page = open(StandardPage.class);
        page.shouldExists();

        MultiFormWidget multiForm = page.regions().region(0, SimpleRegion.class)
                .content().widget(MultiFormWidget.class);
        multiForm.shouldExists();
        FormWidget helperForm = page.regions().region(0, SimpleRegion.class)
                .content().widget(1, FormWidget.class);
        helperForm.fields().shouldHaveSize(0);
        ButtonField copy = multiForm.form(0).fields().field("COPY", ButtonField.class);
        copy.shouldExists();
        copy.click();
        helperForm.fields().shouldHaveSize(2);
        helperForm.fields().field(0).control(InputText.class).shouldHaveValue("Иванов");
        helperForm.fields().field(1).control(InputText.class).shouldHaveValue("Иван");
        multiForm.form(1).fields().field("COPY", ButtonField.class).click();
        helperForm.fields().shouldHaveSize(4);
        helperForm.fields().field(2).control(InputText.class).shouldHaveValue("Петров");
        helperForm.fields().field(3).control(InputText.class).shouldHaveValue("Петр");
    }

    @Test
    void testCRUD() {
        builder.sources(new CompileInfo("net/n2oapp/framework/autotest/action/edit_list/crud_table/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/action/edit_list/crud_table/modal.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/action/edit_list/crud_table/update.page.xml"));

        StandardPage page = open(StandardPage.class);
        page.shouldExists();

        TableWidget table = page.regions().region(0, SimpleRegion.class).content().widget(TableWidget.class);
        Button addButton = page.regions().region(0, SimpleRegion.class).content().widget(1, FormWidget.class).toolbar().topLeft().button("Добавить документ");

        Modal modalPage = N2oSelenide.modal();
        InputText description = modalPage.content(SimplePage.class).widget(FormWidget.class).fields().field("description").control(InputText.class);
        InputText url = modalPage.content(SimplePage.class).widget(FormWidget.class).fields().field("url").control(InputText.class);
        Button saveButton = modalPage.content(SimplePage.class).widget(FormWidget.class).toolbar().topLeft().button(SAVE_BUTTON_LABEL);

        table.columns().rows().shouldHaveSize(0);
        addButton.click();
        modalPage.shouldExists();
        description.click();
        description.setValue("test2");
        url.click();
        url.setValue("test2url");
        saveButton.click();
        modalPage.close();

        table.columns().rows().shouldHaveSize(1);
        table.columns().rows().row(0).cell(0).shouldHaveText("test2");
        table.columns().rows().row(0).cell(1).shouldHaveText("test2url");

        addButton.click();
        modalPage.shouldExists();
        description.click();
        description.setValue("test1");
        url.click();
        url.setValue("test1url");
        saveButton.click();
        modalPage.close();

        table.columns().rows().shouldHaveSize(2);
        table.columns().rows().row(0).cell(0).shouldHaveText("test2");
        table.columns().rows().row(0).cell(1).shouldHaveText("test2url");
        table.columns().rows().row(1).cell(0).shouldHaveText("test1");
        table.columns().rows().row(1).cell(1).shouldHaveText("test1url");

        table.columns().rows().row(1).cell(2, ToolbarCell.class).toolbar().button("update").click();
        modalPage.shouldExists();
        description.shouldHaveValue("test1");
        url.shouldHaveValue("test1url");
        description.click();
        description.setValue("update-test1");
        url.click();
        url.setValue("update-test1url");
        saveButton.click();
        modalPage.close();

        table.columns().rows().shouldHaveSize(2);
        table.columns().rows().row(0).cell(0).shouldHaveText("test2");
        table.columns().rows().row(0).cell(1).shouldHaveText("test2url");
        table.columns().rows().row(1).cell(0).shouldHaveText("update-test1");
        table.columns().rows().row(1).cell(1).shouldHaveText("update-test1url");

        table.columns().rows().row(1).cell(2, ToolbarCell.class).toolbar().button("delete").click();
        table.columns().rows().shouldHaveSize(1);
        table.columns().rows().row(0).cell(0).shouldHaveText("test2");
        table.columns().rows().row(0).cell(1).shouldHaveText("test2url");
    }

    @Test
    void testCreateDeleteMany() {
        builder.sources(new CompileInfo("net/n2oapp/framework/autotest/action/edit_list/delete_many/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/action/edit_list/delete_many/add.page.xml"));

        StandardPage page = open(StandardPage.class);
        page.shouldExists();

        TableWidget table = page.regions().region(0, SimpleRegion.class).content().widget(TableWidget.class);
        Button addButton = page.toolbar().bottomLeft().button("Добавить");
        Button deleteButton = page.toolbar().bottomLeft().button("Удалить");

        Modal addModal = N2oSelenide.modal();
        Button addButtonModal = addModal.toolbar().bottomRight().button("Добавить");
        InputSelect items = addModal.content(StandardPage.class).regions().region(0, SimpleRegion.class).content().widget(FormWidget.class).fields().field("items").control(InputSelect.class);

        addButton.click();
        addModal.shouldExists();
        items.openPopup();
        items.dropdown().selectMulti(0, 2);
        addButtonModal.click();
        table.columns().rows().shouldHaveSize(2);
        table.columns().rows().row(0).cell(1).shouldHaveText("test1");
        table.columns().rows().row(1).cell(1).shouldHaveText("test3");

        addButton.click();
        addModal.shouldExists();
        items.openPopup();
        items.dropdown().selectMulti(1, 3);
        addButtonModal.click();
        table.columns().rows().shouldHaveSize(4);
        table.columns().rows().row(0).cell(1).shouldHaveText("test1");
        table.columns().rows().row(1).cell(1).shouldHaveText("test3");
        table.columns().rows().row(2).cell(1).shouldHaveText("test2");
        table.columns().rows().row(3).cell(1).shouldHaveText("test4");

        table.columns().rows().shouldHaveSize(4);
        table.columns().rows().row(0).cell(0, CheckboxCell.class).setChecked(true);
        table.columns().rows().row(3).cell(0, CheckboxCell.class).setChecked(true);
        deleteButton.click();

        table.columns().rows().shouldHaveSize(2);
        table.columns().rows().row(0).cell(1).shouldHaveText("test3");
        table.columns().rows().row(1).cell(1).shouldHaveText("test2");


        table.columns().rows().row(1).cell(0, CheckboxCell.class).setChecked(true);
        deleteButton.click();
        table.columns().rows().shouldHaveSize(1);
    }
}
