package net.n2oapp.framework.autotest.condition.field.dependency.fetch_value;

import com.codeborne.selenide.Condition;
import net.n2oapp.framework.autotest.api.collection.Fields;
import net.n2oapp.framework.autotest.api.component.control.Checkbox;
import net.n2oapp.framework.autotest.api.component.control.InputText;
import net.n2oapp.framework.autotest.api.component.field.StandardField;
import net.n2oapp.framework.autotest.api.component.fieldset.SimpleFieldSet;
import net.n2oapp.framework.autotest.api.component.page.SimplePage;
import net.n2oapp.framework.autotest.api.component.widget.form.FormWidget;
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
 * Автотест, проверяющий fetch-value зависимость у полей
 */
class FieldFetchValueDependencyAT extends AutoTestBase {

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
                new N2oAllPagesPack(),
                new N2oAllDataPack(),
                new N2oApplicationPack()
        );
    }

    @Test
    void test() {
        setResourcePath("net/n2oapp/framework/autotest/condition/field/dependency/fetch_value/simple");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/condition/field/dependency/fetch_value/simple/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/condition/field/dependency/fetch_value/simple/test.query.xml")
        );

        SimplePage page = open(SimplePage.class);
        page.shouldExists();

        Fields fields = page.widget(FormWidget.class).fieldsets().fieldset(0, SimpleFieldSet.class).fields();

        InputText inputText1 = fields.field("Введите id").control(InputText.class);
        InputText inputText2 = fields.field("Должно появиться имя").control(InputText.class);
        InputText inputText3 = fields.field("Должно появиться имя при id больше 1").control(InputText.class);

        inputText1.clickPlusStepButton();
        inputText1.shouldHaveValue("1");
        inputText2.shouldHaveValue("test1");
        inputText3.shouldBeEmpty();

        inputText1.clickPlusStepButton();
        inputText1.shouldHaveValue("2");
        inputText2.shouldHaveValue("test2");
        inputText3.shouldHaveValue("test2");

        inputText1.clickPlusStepButton();
        inputText1.shouldHaveValue("3");
        inputText2.shouldBeEmpty();
        inputText3.shouldBeEmpty();

        inputText1.clickMinusStepButton();
        inputText1.shouldHaveValue("2");
        inputText2.shouldHaveValue("test2");
        inputText3.shouldHaveValue("test2");

        inputText1.clickMinusStepButton();
        inputText1.shouldHaveValue("1");
        inputText2.shouldHaveValue("test1");
        inputText3.shouldHaveValue("test2");

        // проверка, что для скрытых полей fetch-value не срабатывает
        Checkbox hide_inputs = page.widget(FormWidget.class).fields().field("Скрыть зависимые поля").control(Checkbox.class);
        hide_inputs.setChecked(true);
        inputText2.shouldBeHidden();
        inputText3.shouldBeHidden();

        inputText1.setValue("3");
        hide_inputs.setChecked(false);
        inputText2.shouldBeVisible();
        inputText3.shouldBeVisible();
        inputText2.shouldHaveValue("test1");
        inputText3.shouldHaveValue("test2");

        inputText1.setValue("4");
        inputText2.shouldBeEmpty();
        inputText3.shouldBeEmpty();

    }

    @Test
    void testRequired() {
        setResourcePath("net/n2oapp/framework/autotest/condition/field/dependency/fetch_value/required");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/condition/field/dependency/fetch_value/required/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/condition/field/dependency/fetch_value/required/data.query.xml")
        );

        SimplePage page = open(SimplePage.class);
        page.shouldExists();

        Fields fields = page.widget(FormWidget.class).fieldsets().fieldset(0, SimpleFieldSet.class).fields();

        InputText value = fields.field("value").control(InputText.class);
        StandardField field1 = fields.field("Должно появиться имя (сразу)");
        StandardField field2 = fields.field("Должно появиться имя (apply-on-init='false')");

        value.shouldHaveValue("3");
        field1.control(InputText.class).shouldBeEmpty();
        field2.control(InputText.class).shouldBeEmpty();
        field1.shouldHaveValidationMessage(Condition.empty);
        field2.shouldHaveValidationMessage(Condition.empty);

        field1.control(InputText.class).click();
        field2.control(InputText.class).click();
        page.element().click();
        field1.shouldHaveValidationMessage(Condition.exist);
        field2.shouldHaveValidationMessage(Condition.exist);

        value.setValue("2");
        field1.control(InputText.class).shouldHaveValue("test2");
        field2.control(InputText.class).shouldHaveValue("test2");
        field1.shouldHaveValidationMessage(Condition.empty);
        field2.shouldHaveValidationMessage(Condition.empty);
    }

    @Test
    void testHiddenField() {
        setResourcePath("net/n2oapp/framework/autotest/condition/field/dependency/fetch_value/hidden");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/condition/field/dependency/fetch_value/hidden/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/condition/field/dependency/fetch_value/hidden/test.query.xml")
        );

        SimplePage page = open(SimplePage.class);
        page.shouldExists();

        Fields fields = page.widget(FormWidget.class).fieldsets().fieldset(0, SimpleFieldSet.class).fields();

        StandardField valueField = fields.field("inputValue");
        InputText valueInput = valueField.control(InputText.class);
        valueInput.shouldHaveValue("1");

        StandardField dependOnHidden = fields.field("dependOnHidden");
        InputText visibleField = dependOnHidden.control(InputText.class);
        visibleField.shouldHaveValue("orgs1");

        valueInput.setValue("2");
        visibleField.shouldHaveValue("orgs2");
    }
}
