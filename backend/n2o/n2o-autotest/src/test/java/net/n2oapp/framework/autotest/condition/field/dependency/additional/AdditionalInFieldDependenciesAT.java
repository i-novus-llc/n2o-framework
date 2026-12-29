package net.n2oapp.framework.autotest.condition.field.dependency.additional;

import net.n2oapp.framework.autotest.api.component.control.InputText;
import net.n2oapp.framework.autotest.api.component.control.RadioGroup;
import net.n2oapp.framework.autotest.api.component.field.StandardField;
import net.n2oapp.framework.autotest.api.component.page.SimplePage;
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
 * Тест $additional в зависимостях полей
 */
class AdditionalInFieldDependenciesAT extends AutoTestBase {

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
    void testAdditional() {
        setResourcePath("net/n2oapp/framework/autotest/condition/field/dependency/additional");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/condition/field/dependency/additional/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/condition/field/dependency/additional/test.query.xml")
        );

        SimplePage page = open(SimplePage.class);
        page.shouldExists();

        TableWidget table = page.widget(TableWidget.class);
        StandardField radio = table.filters().fields().field(0);
        RadioGroup radioInput = radio.control(RadioGroup.class);
        InputText price = table.filters().fields().field("price").control(InputText.class);
        InputText name = table.filters().fields().field("name").control(InputText.class);
        InputText price2 = table.filters().fields().field("price2").control(InputText.class);
        InputText name2 = table.filters().fields().field("name2").control(InputText.class);

        radio.shouldHaveLabel("Показать новые (2)");
        radioInput.shouldBeChecked("_ALL");
        table.columns().rows().shouldHaveSize(3);
        price.shouldBeVisible();
        price2.shouldBeVisible();
        name.shouldBeEnabled();
        name2.shouldBeEnabled();

        radioInput.check("_FALSE");
        radio.shouldHaveLabel("Показать новые (0)");
        radioInput.shouldBeChecked("_FALSE");
        table.columns().rows().shouldHaveSize(1);
        price.shouldBeHidden();
        price2.shouldBeHidden();
        name.shouldBeDisabled();
        name2.shouldBeDisabled();
    }
}
