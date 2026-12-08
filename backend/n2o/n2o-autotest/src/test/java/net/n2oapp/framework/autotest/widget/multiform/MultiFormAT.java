package net.n2oapp.framework.autotest.widget.multiform;

import com.codeborne.selenide.Condition;
import net.n2oapp.framework.autotest.api.component.button.StandardButton;
import net.n2oapp.framework.autotest.api.component.control.Checkbox;
import net.n2oapp.framework.autotest.api.component.control.DateInput;
import net.n2oapp.framework.autotest.api.component.control.InputText;
import net.n2oapp.framework.autotest.api.component.field.ButtonField;
import net.n2oapp.framework.autotest.api.component.field.StandardField;
import net.n2oapp.framework.autotest.api.component.page.SimplePage;
import net.n2oapp.framework.autotest.api.component.widget.form.FormWidget;
import net.n2oapp.framework.autotest.api.component.widget.multi_form.MultiFormWidget;
import net.n2oapp.framework.autotest.run.AutoTestBase;
import net.n2oapp.framework.config.N2oApplicationBuilder;
import net.n2oapp.framework.config.metadata.pack.N2oAllDataPack;
import net.n2oapp.framework.config.metadata.pack.N2oAllPagesPack;
import net.n2oapp.framework.config.metadata.pack.N2oApplicationPack;
import net.n2oapp.framework.config.selective.CompileInfo;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Alert;

import static com.codeborne.selenide.Selenide.switchTo;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Автотест для виджета Мульти-форма
 */
class MultiFormAT extends AutoTestBase {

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
    }

    @Test
    void testCreateUpdateDelete() {
        setResourcePath("net/n2oapp/framework/autotest/widget/multiform/");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/widget/multiform/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/multiform/test.query.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/multiform/test.object.xml")
        );
        SimplePage page = open(SimplePage.class);
        page.shouldExists();

        MultiFormWidget multiForm = page.widget(MultiFormWidget.class);
        multiForm.shouldHaveSize(2);
        multiForm.form(0).fields().field("Имя").control(InputText.class).shouldHaveValue("Иван");
        multiForm.form(1).fields().field("Имя").control(InputText.class).shouldHaveValue("Пётр");
        multiForm.paging().shouldHaveTotalElements(4);
        multiForm.paging().selectPage("2");
        multiForm.paging().shouldHaveActivePage("2");
        multiForm.shouldHaveSize(2);
        multiForm.form(0).fields().field("Имя").control(InputText.class).shouldHaveValue("Сидор");
        multiForm.form(1).fields().field("Имя").control(InputText.class).shouldHaveValue("Фёдор");

        multiForm.toolbar().topLeft().button("Добавить").click();
        multiForm.shouldHaveSize(3);
        multiForm.paging().shouldHaveTotalElements(4);
        multiForm.form(0).fields().field("Имя").control(InputText.class).shouldBeEmpty();
        InputText newName = multiForm.form(0).fields().field("Имя").control(InputText.class);
        newName.setValue("Семён");

        multiForm.form(0).fields().field("Сохранить", ButtonField.class).click();
        multiForm.shouldHaveSize(2);
        multiForm.paging().shouldHaveTotalElements(5);
        multiForm.paging().shouldHaveActivePage("2");
        multiForm.paging().selectPage("1");
        multiForm.form(0).fields().field("Имя").control(InputText.class).shouldHaveValue("Семён");
        multiForm.form(1).fields().field("Имя").control(InputText.class).shouldHaveValue("Иван");


        InputText editName = multiForm.form(0).fields().field("Имя").control(InputText.class);
        editName.click();
        editName.setValue("Семён Изменённый");
        editName.shouldHaveValue("Семён Изменённый");
        multiForm.form(0).fields().field("Сохранить", ButtonField.class).click();
        multiForm.shouldHaveSize(2);
        multiForm.paging().shouldHaveTotalElements(5);
        multiForm.form(0).fields().field("Имя").control(InputText.class).shouldHaveValue("Семён Изменённый");

        multiForm.form(0).fields().field("Удалить", ButtonField.class).click();
        multiForm.paging().shouldHaveTotalElements(4);
        multiForm.shouldHaveSize(2);
        multiForm.form(0).fields().field("Имя").control(InputText.class).shouldHaveValue("Иван");
        multiForm.form(1).fields().field("Имя").control(InputText.class).shouldHaveValue("Пётр");
    }

    @Test
    void testUnsavedPromptDataTrue() {
        setResourcePath("net/n2oapp/framework/autotest/widget/multiform/");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/widget/multiform/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/multiform/test.query.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/multiform/test.object.xml")
        );
        SimplePage page = open(SimplePage.class);
        page.shouldExists();

        MultiFormWidget multiForm = page.widget(MultiFormWidget.class);
        multiForm.shouldHaveSize(2);
        multiForm.paging().shouldHaveActivePage("1");
        multiForm.form(0).fields().field("Имя").control(InputText.class).shouldHaveValue("Иван");
        multiForm.form(1).fields().field("Имя").control(InputText.class).shouldHaveValue("Пётр");
        multiForm.toolbar().topLeft().button("Добавить").click();
        multiForm.shouldHaveSize(3);
        multiForm.form(0).fields().field("Имя").control(InputText.class).setValue("Иван 2");
        multiForm.paging().selectPage("2");
        Alert alert = switchTo().alert();
        assertThat(alert.getText()).isEqualTo("Все несохраненные данные будут утеряны, вы уверены, что хотите уйти?");
        alert.dismiss();
        multiForm.paging().shouldHaveActivePage("1");
        multiForm.form(0).fields().field("Имя").control(InputText.class).shouldHaveValue("Иван 2");

        multiForm.paging().selectPage("2");
        assertThat(alert.getText()).isEqualTo("Все несохраненные данные будут утеряны, вы уверены, что хотите уйти?");
        alert.accept();
        multiForm.paging().shouldHaveActivePage("2");
        multiForm.shouldHaveSize(2);
        multiForm.form(0).fields().field("Имя").control(InputText.class).shouldHaveValue("Сидор");
        multiForm.form(1).fields().field("Имя").control(InputText.class).shouldHaveValue("Фёдор");
    }


    @Test
    void testUnsavedPromptDataFalse() {
        setResourcePath("net/n2oapp/framework/autotest/widget/multiform/unsaved_data_prompt/");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/widget/multiform/unsaved_data_prompt/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/multiform/unsaved_data_prompt/test.query.xml")
        );
        SimplePage page = open(SimplePage.class);
        page.shouldExists();

        MultiFormWidget multiForm = page.widget(MultiFormWidget.class);
        multiForm.shouldHaveSize(2);
        multiForm.form(0).fields().field("Имя").control(InputText.class).shouldHaveValue("Иван");
        multiForm.form(1).fields().field("Имя").control(InputText.class).shouldHaveValue("Пётр");

        multiForm.toolbar().topLeft().button("Добавить").click();
        multiForm.shouldHaveSize(3);
        multiForm.form(0).fields().field("Имя").control(InputText.class).setValue("Иван 2");
        multiForm.paging().selectPage("2");
        multiForm.paging().shouldHaveActivePage("2");
        multiForm.form(0).fields().field("Имя").control(InputText.class).shouldHaveValue("Сидор");
    }

    @Test
    void testValidations() {
        setResourcePath("net/n2oapp/framework/autotest/widget/multiform/validations/");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/widget/multiform/validations/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/multiform/validations/test.object.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/multiform/validations/test.query.xml")
        );
        SimplePage page = open(SimplePage.class);
        page.shouldExists();

        MultiFormWidget multiForm = page.widget(MultiFormWidget.class);
        multiForm.shouldHaveSize(2);
        multiForm.toolbar().topLeft().button("Добавить").click();
        multiForm.form(0).fields().field("Имя").control(InputText.class).click();
        multiForm.form(0).fields().field("Фамилия").control(InputText.class).setValue("Пе");
        multiForm.form(0).fields().field("Имя").control(InputText.class).click();
        multiForm.form(0).fields().field("Имя").shouldHaveValidationMessage(Condition.text(REQUIRED_VALIDATION_MESSAGE));
        multiForm.form(0).fields().field("Фамилия").shouldHaveValidationMessage(Condition.text("Сработала валидация"));
        multiForm.form(1).fields().field("Имя").shouldHaveValidationMessage(Condition.empty);
        multiForm.form(1).fields().field("Фамилия").shouldHaveValidationMessage(Condition.empty);

        multiForm.toolbar().topLeft().button("Добавить").click();
        multiForm.form(0).fields().field("Имя").shouldHaveValidationMessage(Condition.empty);
        multiForm.form(0).fields().field("Фамилия").shouldHaveValidationMessage(Condition.empty);
        multiForm.form(1).fields().field("Имя").shouldHaveValidationMessage(Condition.text(REQUIRED_VALIDATION_MESSAGE));
        multiForm.form(1).fields().field("Фамилия").shouldHaveValidationMessage(Condition.text("Сработала валидация"));

        multiForm.form(0).fields().field("Удалить", ButtonField.class).click();
        multiForm.form(0).fields().field("Имя").shouldHaveValidationMessage(Condition.text(REQUIRED_VALIDATION_MESSAGE));
        multiForm.form(0).fields().field("Фамилия").shouldHaveValidationMessage(Condition.text("Сработала валидация"));
        multiForm.form(1).fields().field("Имя").shouldHaveValidationMessage(Condition.empty);
        multiForm.form(1).fields().field("Фамилия").shouldHaveValidationMessage(Condition.empty);

        multiForm.form(0).fields().field("Удалить", ButtonField.class).click();
        multiForm.form(1).fields().field("Имя").shouldHaveValidationMessage(Condition.empty);
        multiForm.form(1).fields().field("Фамилия").shouldHaveValidationMessage(Condition.empty);

        multiForm.toolbar().topLeft().button("Добавить").click();
        multiForm.form(0).fields().field("Имя").control(InputText.class).click();
        multiForm.form(0).fields().field("Фамилия").control(InputText.class).setValue("Пе");
        multiForm.form(0).fields().field("Имя").control(InputText.class).click();
        multiForm.form(0).fields().field("Имя").shouldHaveValidationMessage(Condition.text(REQUIRED_VALIDATION_MESSAGE));
        multiForm.form(0).fields().field("Фамилия").shouldHaveValidationMessage(Condition.text("Сработала валидация"));
        multiForm.paging().selectPage("2");
        multiForm.paging().shouldHaveActivePage("2");
        multiForm.form(0).fields().field("Имя").shouldHaveValidationMessage(Condition.empty);
        multiForm.form(0).fields().field("Фамилия").shouldHaveValidationMessage(Condition.empty);

        multiForm.toolbar().topLeft().button("Добавить").click();
        multiForm.form(0).fields().field("update", ButtonField.class).click();
        multiForm.form(0).fields().field("Имя").shouldHaveValidationMessage(Condition.text(REQUIRED_VALIDATION_MESSAGE));
    }

    @Test
    void testDependencies() {
        setResourcePath("net/n2oapp/framework/autotest/widget/multiform/dependencies/");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/widget/multiform/dependencies/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/multiform/dependencies/data.query.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/widget/multiform/dependencies/fetchCheck.query.xml")
        );

        SimplePage page = open(SimplePage.class);
        page.shouldExists();

        MultiFormWidget multiForm = page.widget(MultiFormWidget.class);
        multiForm.shouldHaveSize(4);
        checkFormInitialState(multiForm, 0);
        checkFormInitialState(multiForm, 1);

        // Изменение по кнопке Редактировать в 1 форме
        multiForm.form(0).fields().field("Редактировать", ButtonField.class).click();
        checkFormChange(multiForm, 0);
        checkFormInitialState(multiForm, 1);
        multiForm.form(0).fields().field("Сохранить", ButtonField.class).click();
        checkFormInitialState(multiForm, 0);
        checkFormInitialState(multiForm, 1);

        // Изменение по чекбоксу во 1 форме
        multiForm.form(0).fields().field("enabled").control(Checkbox.class).setChecked(true);
        checkFormChange(multiForm, 0);
        checkFormInitialState(multiForm, 1);
        multiForm.form(0).fields().field("enabled").control(Checkbox.class).setChecked(false);
        checkFormInitialState(multiForm, 0);
        checkFormInitialState(multiForm, 1);

        // фильтр со значением-ссылкой внутри <fetch-value>
        StandardField birthday = multiForm.form(0).fields().field("birthday");
        birthday.shouldExists();
        DateInput dateInput = birthday.control(DateInput.class);
        birthday.shouldHaveValidationMessage(Condition.empty);
        dateInput.setValue("01.01.2026");
        birthday.shouldHaveValidationMessage(Condition.exist);
        birthday.shouldHaveValidationMessage(Condition.text("Недостаточно лет"));
        dateInput.setValue("01.01.2000");
        birthday.shouldHaveValidationMessage(Condition.empty);
    }

    @Test
    void testIndexAfterDelete() {
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/widget/multiform/index_after_delete/index.page.xml")
        );

        SimplePage page = open(SimplePage.class);
        page.shouldExists();

        MultiFormWidget multiForm = page.widget(MultiFormWidget.class);
        multiForm.shouldHaveSize(0);
        StandardButton addBtn = multiForm.toolbar().topLeft().button("Добавить");
        addBtn.shouldBeEnabled();

        addBtn.click();
        multiForm.shouldHaveSize(1);

        FormWidget form = multiForm.form(0);
        InputText name = form.fields().field("Название").control(InputText.class);
        ButtonField saveBtn = form.fields().field("Сохранить", ButtonField.class);
        ButtonField deleteBtn = form.fields().field("delete", ButtonField.class);
        ButtonField editBtn = form.fields().field("edit", ButtonField.class);
        ButtonField cancelBtn = form.fields().field("Отменить", ButtonField.class);
        FormWidget form2 = multiForm.form(1);
        ButtonField editBtn2 = form2.fields().field("edit", ButtonField.class);
        ButtonField deleteBtn2 = form2.fields().field("delete", ButtonField.class);

        deleteBtn.shouldBeVisible();
        saveBtn.shouldBeVisible();
        editBtn.shouldBeHidden();
        name.setValue("111");
        saveBtn.click();
        name.shouldBeDisabled();
        deleteBtn.shouldBeHidden();
        saveBtn.shouldBeHidden();
        editBtn.shouldBeVisible();

        addBtn.click();
        multiForm.shouldHaveSize(2);
        name.shouldBeEmpty();
        name.setValue("222");
        saveBtn.click();
        name.shouldBeDisabled();

        addBtn.click();
        multiForm.shouldHaveSize(3);
        name.shouldBeEmpty();
        name.setValue("333");
        saveBtn.click();
        name.shouldBeDisabled();

        // удаляем первую запись
        editBtn.click();
        deleteBtn.click();
        multiForm.shouldHaveSize(2);

        // после удаления последующие записи должны корректно работать
        // не должно быть триггера на все записи сразу, только на одну
        name.shouldHaveValue("222");
        editBtn.click();
        editBtn.shouldBeHidden();
        deleteBtn.shouldBeVisible();
        editBtn2.shouldBeVisible();
        cancelBtn.click();

        editBtn2.click();
        editBtn2.shouldBeHidden();
        deleteBtn2.shouldBeVisible();
        editBtn.shouldBeVisible();
    }

    private static void checkFormInitialState(MultiFormWidget multiForm, int index) {
        multiForm.form(index).fields().field("Редактировать", ButtonField.class).shouldBeVisible();
        multiForm.form(index).fields().field("f1").shouldBeVisible();
        multiForm.form(index).fields().field("Сохранить", ButtonField.class).shouldBeHidden();
        multiForm.form(index).fields().field("f2").shouldBeHidden();
        multiForm.form(index).fields().field("enabled").control(Checkbox.class).shouldNotBeChecked();
    }

    private static void checkFormChange(MultiFormWidget multiForm, int index) {
        multiForm.form(index).fields().field("Редактировать", ButtonField.class).shouldBeHidden();
        multiForm.form(index).fields().field("f1").shouldBeHidden();
        multiForm.form(index).fields().field("Сохранить", ButtonField.class).shouldBeVisible();
        multiForm.form(index).fields().field("f2").shouldBeVisible();
        multiForm.form(index).fields().field("enabled").control(Checkbox.class).shouldBeChecked();
    }
}
