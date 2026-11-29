package net.n2oapp.framework.autotest.condition.field.required;

import com.codeborne.selenide.Condition;
import net.n2oapp.framework.autotest.N2oSelenide;
import net.n2oapp.framework.autotest.api.collection.Fields;
import net.n2oapp.framework.autotest.api.component.button.StandardButton;
import net.n2oapp.framework.autotest.api.component.control.Checkbox;
import net.n2oapp.framework.autotest.api.component.control.InputText;
import net.n2oapp.framework.autotest.api.component.control.RadioGroup;
import net.n2oapp.framework.autotest.api.component.field.ButtonField;
import net.n2oapp.framework.autotest.api.component.field.StandardField;
import net.n2oapp.framework.autotest.api.component.fieldset.MultiFieldSet;
import net.n2oapp.framework.autotest.api.component.fieldset.SimpleFieldSet;
import net.n2oapp.framework.autotest.api.component.modal.Modal;
import net.n2oapp.framework.autotest.api.component.page.SimplePage;
import net.n2oapp.framework.autotest.api.component.page.StandardPage;
import net.n2oapp.framework.autotest.api.component.region.SimpleRegion;
import net.n2oapp.framework.autotest.api.component.snippet.Alert;
import net.n2oapp.framework.autotest.api.component.widget.form.FormWidget;
import net.n2oapp.framework.autotest.api.component.widget.table.TableWidget;
import net.n2oapp.framework.autotest.run.AutoTestBase;
import net.n2oapp.framework.config.N2oApplicationBuilder;
import net.n2oapp.framework.config.metadata.pack.N2oAllPack;
import net.n2oapp.framework.config.metadata.pack.N2oApplicationPack;
import net.n2oapp.framework.config.selective.CompileInfo;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Автотест для проверки появления сообщения о обязательности поля
 */
class FieldRequiredAT extends AutoTestBase {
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
                new N2oAllPack()
        );
    }

    @Test
    void defaultValue() {
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/condition/field/required/simpleValue/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/condition/field/required/simpleValue/myObject.object.xml")
        );

        SimplePage page = open(SimplePage.class);
        page.shouldExists();

        FormWidget formWidget = page.widget(FormWidget.class);
        formWidget.shouldExists();
        StandardField surNameField = formWidget.fieldsets().fieldset(0, SimpleFieldSet.class).fields().field("Фамилия (Заполнить только это поле!)");
        InputText inputTextSurname = surNameField.control(InputText.class);
        inputTextSurname.shouldExists();
        inputTextSurname.shouldBeEnabled();
        inputTextSurname.click();
        inputTextSurname.setValue("Фамилия");

        StandardButton button = formWidget.toolbar().bottomLeft().button("Создать");
        button.shouldBeEnabled();
        button.click();

        StandardField nameField = formWidget.fieldsets().fieldset(0, SimpleFieldSet.class).fields().field("Имя");
        nameField.shouldHaveValidationMessage(Condition.text(REQUIRED_VALIDATION_MESSAGE));
        InputText inputTextName = nameField.control(InputText.class);
        inputTextName.shouldExists();
        inputTextName.shouldBeEnabled();
        inputTextName.click();
        inputTextName.setValue("Имя");

        button.click();

        nameField.shouldHaveValidationMessage(Condition.empty);

        page.alerts(Alert.PlaceEnum.TOP).alert(0).shouldHaveText(SUCCESS_ALERT_MESSAGE);
    }

    @Test
    void expressionValue() {
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/condition/field/required/expression/index.page.xml")
        );

        final SimplePage page = open(SimplePage.class);
        page.shouldExists();

        final Fields fields = page.widget(FormWidget.class).fields();
        final RadioGroup fieldEnabled = fields.field("type").control(RadioGroup.class);
        final InputText field = fields.field("message").control(InputText.class);

        fieldEnabled.check("required");

        field.click();
        fields.field("message").shouldBeRequired();

        fieldEnabled.check("not required");

        field.click();
        fields.field("message").shouldNotBeRequired();
    }

    @Test
    void testModal() {
        setResourcePath("net/n2oapp/framework/autotest/condition/field/required/modal");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/condition/field/required/modal/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/condition/field/required/modal/data.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/condition/field/required/modal/data.query.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/condition/field/required/modal/data.object.xml")
        );

        StandardPage page = open(StandardPage.class);
        page.shouldExists();

        TableWidget table = page.regions().region(0, SimpleRegion.class).content().widget(TableWidget.class);
        table.shouldBeVisible();
        table.columns().rows().shouldHaveSize(0);
        StandardButton createButton = table.toolbar().topLeft().button("Создать");
        createButton.click();

        Modal modal = N2oSelenide.modal();
        modal.shouldExists();

        Fields fields = modal.content(StandardPage.class).regions().region(0, SimpleRegion.class).content()
                .widget(FormWidget.class).fields();
        StandardField field1 = fields.field("Имя");
        StandardField field2 = fields.field("Тип");

        field1.control(InputText.class).setValue("test message");
        modal.toolbar().bottomRight().button(SAVE_BUTTON_LABEL).click();
        field2.shouldHaveValidationMessage(Condition.text(REQUIRED_VALIDATION_MESSAGE));
        field2.control(InputText.class).setValue("test message");
        field2.shouldHaveValidationMessage(Condition.empty);
        modal.toolbar().bottomRight().button("Закрыть").click();

        createButton.click();
        field1.shouldHaveValidationMessage(Condition.empty);
        field2.shouldHaveValidationMessage(Condition.empty);
    }


    @Test
    void testValidations() {
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/condition/field/required/validations/index.page.xml")
        );

        SimplePage page = open(SimplePage.class);
        page.shouldExists();
        FormWidget form = page.widget(FormWidget.class);

        StandardField fieldA = form.fields().field(3);
        StandardField fieldB = form.fields().field(4);
        StandardField fieldC = form.fields().field(5);
        StandardField fieldD = form.fields().field(6);

        MultiFieldSet multiSet = form.fieldsets().fieldset(0, MultiFieldSet.class);
        StandardField fieldE = multiSet.item(0).fields().field("E");
        multiSet.clickAddButton("add submulti");
        MultiFieldSet subMultiSet = multiSet.item(0).fieldsets().fieldset(0, MultiFieldSet.class);
        StandardField fieldF = subMultiSet.item(0).fields().field(0);
        StandardField fieldG = subMultiSet.item(0).fields().field(1);

        // Исходное состояние
        fieldA.control(InputText.class).shouldBeEmpty();
        fieldB.control(InputText.class).shouldBeEmpty();
        fieldC.control(InputText.class).shouldBeEmpty();
        fieldD.control(InputText.class).shouldBeEmpty();
        fieldE.control(InputText.class).shouldBeEmpty();
        fieldF.control(InputText.class).shouldHaveValue("10");
        fieldG.control(InputText.class).shouldHaveValue("5");

        fieldB.shouldHaveValidationMessage(Condition.empty);
        fieldC.shouldHaveValidationMessage(Condition.empty);
        fieldD.shouldHaveValidationMessage(Condition.empty);
        fieldE.shouldHaveValidationMessage(Condition.empty);
        fieldF.shouldHaveValidationMessage(Condition.empty);

        // Ставим значение в поле А
        fieldA.control(InputText.class).setValue("1");

        fieldB.shouldHaveValidationMessage(Condition.empty);
        fieldC.shouldHaveValidationMessage(Condition.empty);
        fieldD.shouldHaveValidationMessage(Condition.empty);
        fieldE.shouldHaveValidationMessage(Condition.empty);
        fieldF.shouldHaveValidationMessage(Condition.empty);

        // Нажимаем кнопку validate
        StandardButton validateButton = form.toolbar().bottomLeft().button("validate");
        validateButton.shouldBeEnabled();
        validateButton.click();

        fieldB.shouldHaveValidationMessage(Condition.text(REQUIRED_VALIDATION_MESSAGE));
        fieldC.shouldHaveValidationMessage(Condition.text(REQUIRED_VALIDATION_MESSAGE));
        fieldD.shouldHaveValidationMessage(Condition.text(REQUIRED_VALIDATION_MESSAGE));
        fieldE.shouldHaveValidationMessage(Condition.text(REQUIRED_VALIDATION_MESSAGE));
        fieldF.shouldHaveValidationMessage(Condition.text("Не может быть больше чем E"));
    }

    @Test
    void notRequired() {
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/condition/field/required/notRequired/index.page.xml")
        );

        SimplePage page = open(SimplePage.class);
        page.shouldExists();
        FormWidget form = page.widget(FormWidget.class);
        form.fields().shouldHaveSize(7);
        Checkbox checkbox = form.fields().field("required").control(Checkbox.class);
        checkbox.shouldExists();
        checkbox.shouldBeChecked();

        ButtonField buttonField = form.fields().field("validate", ButtonField.class);
        buttonField.shouldExists();
        buttonField.click();

        StandardField inputText = form.fields().field("input-text");
        inputText.shouldHaveValidationMessage(Condition.exist);
        StandardField inputSelect = form.fields().field("input-select");
        inputSelect.shouldHaveValidationMessage(Condition.exist);
        StandardField multi = form.fields().field("input-select multi");
        multi.shouldHaveValidationMessage(Condition.exist);
        StandardField field = form.fields().field("field");
        field.shouldHaveValidationMessage(Condition.exist);
        StandardField dateInterval = form.fields().field("date-interval");
        dateInterval.shouldHaveValidationMessage(Condition.exist);

        checkbox.setChecked(false);
        checkbox.shouldNotBeChecked();

        inputText.shouldHaveValidationMessage(Condition.empty);
        inputSelect.shouldHaveValidationMessage(Condition.empty);
        multi.shouldHaveValidationMessage(Condition.empty);
        field.shouldHaveValidationMessage(Condition.empty);
        dateInterval.shouldHaveValidationMessage(Condition.empty);
    }
}
