package net.n2oapp.framework.config.metadata.validation.widget;

import net.n2oapp.framework.config.N2oApplicationBuilder;
import net.n2oapp.framework.config.metadata.pack.N2oAllValidatorsPack;
import net.n2oapp.framework.config.metadata.pack.N2oPagesPack;
import net.n2oapp.framework.config.metadata.pack.N2oRegionsPack;
import net.n2oapp.framework.config.metadata.pack.N2oWidgetsPack;
import net.n2oapp.framework.config.test.SourceValidationTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TreeValidatorTest extends SourceValidationTestBase {

    private static final String PATH = "net/n2oapp/framework/config/metadata/validation/widget/tree/";

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
    }

    @Override
    protected void configure(N2oApplicationBuilder builder) {
        super.configure(builder);
        builder.packs(new N2oPagesPack(), new N2oRegionsPack(), new N2oWidgetsPack(),
                new N2oAllValidatorsPack());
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
    void testInternalDatasource() {
        assertValidationError(PATH + "testInternalDatasource.widget.xml",
                "Источник данных 'ds' ссылается на несуществующую выборку 'missing'");
    }

    @Test
    void testEmptyDependency() {
        assertValidationError(PATH + "testEmptyDependency.widget.xml",
                "Зависимость виджета 'testEmptyDependency' имеет пустое тело");
    }

    @Test
    void testValidTree() {
        validate(PATH + "testValidTree.page.xml");
    }
}
