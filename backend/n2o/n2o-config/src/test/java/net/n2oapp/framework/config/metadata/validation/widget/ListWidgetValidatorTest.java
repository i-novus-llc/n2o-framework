package net.n2oapp.framework.config.metadata.validation.widget;

import net.n2oapp.framework.api.metadata.validation.exception.N2oMetadataValidationException;
import net.n2oapp.framework.config.N2oApplicationBuilder;
import net.n2oapp.framework.config.metadata.pack.*;
import net.n2oapp.framework.config.test.SourceValidationTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ListWidgetValidatorTest extends SourceValidationTestBase {

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
    }

    @Override
    protected void configure(N2oApplicationBuilder builder) {
        super.configure(builder);
        builder.packs(new N2oPagesPack(), new N2oWidgetsPack(), new N2oActionsPack(),
                new N2oCellsV3IOPack(), new N2oAllValidatorsPack());
    }

    @Test
    void testSwitchWithoutValueFieldId() {
        N2oMetadataValidationException exception = assertThrows(N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/widget/list/testSwitchWithoutValueFieldId.page.xml"));
        assertEquals("Для ячейки \"<switch>\" виджета 'users' не указано значение 'value-field-id'", exception.getMessage());
    }

    @Test
    void testEditWithoutField() {
        N2oMetadataValidationException exception = assertThrows(N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/widget/list/testEditWithoutField.widget.xml"));
        assertEquals("У ячейки \"<edit>\" виджета 'testEditWithoutField' не задано поле ввода", exception.getMessage());
    }

    @Test
    void testEmptyToolbar() {
        N2oMetadataValidationException exception = assertThrows(N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/widget/list/testEmptyToolbar.widget.xml"));
        assertEquals("Не заданы элементы или атрибут 'generate' в \"<toolbar>\"-ячейке виджета 'testEmptyToolbar'",
                exception.getMessage());
    }

    @Test
    void testUnknownAction() {
        N2oMetadataValidationException exception = assertThrows(N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/widget/list/testUnknownAction.widget.xml"));
        assertEquals("Для компонента с 'action-id=\"missing\"' не найдены действия \"<actions>\"", exception.getMessage());
    }

    @Test
    void testValidContent() {
        assertDoesNotThrow(() -> validate("net/n2oapp/framework/config/metadata/validation/widget/list/testValidContent.widget.xml"));
    }
}
