package net.n2oapp.framework.config.metadata.validation.widget;

import net.n2oapp.framework.config.N2oApplicationBuilder;
import net.n2oapp.framework.config.metadata.pack.*;
import net.n2oapp.framework.config.test.SourceValidationTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CustomWidgetValidatorTest extends SourceValidationTestBase {

    private static final String PATH = "net/n2oapp/framework/config/metadata/validation/widget/custom/";

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
    }

    @Override
    protected void configure(N2oApplicationBuilder builder) {
        super.configure(builder);
        builder.packs(new N2oPagesPack(), new N2oRegionsPack(), new N2oWidgetsPack(),
                new N2oActionsPack(), new N2oAllValidatorsPack());
    }

    @Test
    void testMissingDatasource() {
        assertValidationError(PATH + "testMissingDatasource.page.xml",
                "Виджет 'main' ссылается на несуществующий источник данных 'missing'");
    }

    @Test
    void testMissingActionId() {
        assertValidationError(PATH + "testMissingActionId.widget.xml",
                "Не задан 'id' у \"<action>\" виджета 'testMissingActionId'");
    }

    @Test
    void testEmptyToolbar() {
        assertValidationError(PATH + "testEmptyToolbar.widget.xml",
                "Не заданы элементы или атрибут 'generate' в тулбаре виджета 'testEmptyToolbar'");
    }

    @Test
    void testInvalidAction() {
        assertValidationError(PATH + "testInvalidAction.widget.xml",
                "Действие \"<refresh>\" ссылается на несуществующий источник данных 'missing'");
    }

    @Test
    void testValidCustomWidget() {
        validate(PATH + "testValidCustomWidget.page.xml");
    }
}
