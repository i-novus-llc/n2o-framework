package net.n2oapp.framework.config.metadata.validation;

import net.n2oapp.framework.api.metadata.validation.exception.N2oMetadataValidationException;
import net.n2oapp.framework.config.N2oApplicationBuilder;
import net.n2oapp.framework.config.metadata.pack.N2oObjectsPack;
import net.n2oapp.framework.config.metadata.validation.standard.object.ObjectValidator;
import net.n2oapp.framework.config.test.SourceValidationTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Тестирование валидации объектов
 */
class ObjectValidatorTest extends SourceValidationTestBase {

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
    }

    @Override
    protected void configure(N2oApplicationBuilder builder) {
        super.configure(builder);
        builder.packs(new N2oObjectsPack());
        builder.validators(new ObjectValidator());
    }

    @Test
    void testCheckForUniqueFields() {
        N2oMetadataValidationException exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/checkForUniqueFields.object.xml"));
        assertEquals("Поле 'id' встречается более чем один раз в объекте 'checkForUniqueFields'", exception.getMessage());
    }

    @Test
    void testCheckForUniqueOperations() {
        N2oMetadataValidationException exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/checkForUniqueOperations.object.xml"));
        assertEquals("Операция 'create' встречается более чем один раз в объекте 'checkForUniqueOperations'", exception.getMessage());
    }

    @Test
    void testCheckForUniqueValidations() {
        N2oMetadataValidationException exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/checkForUniqueValidations.object.xml"));
        assertEquals("Валидация 'nonEmpty' встречается более чем один раз в объекте 'checkForUniqueValidations'", exception.getMessage());
    }

    @Test
    void testCheckValidationSide() {
        N2oMetadataValidationException exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/checkValidationSide.object.xml"));
        assertEquals("Атрибут 'side' валидации 'test' операции 'op' объекта 'checkValidationSide' не может иметь значение 'client'", exception.getMessage());
        exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/checkValidationSideForWhiteList.object.xml"));
        assertEquals("Атрибут 'side' валидации 'test' операции 'op' объекта 'checkValidationSideForWhiteList' не может иметь значение 'client'", exception.getMessage());
    }

    @Test
    void testFieldIdExistence() {
        N2oMetadataValidationException exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/checkFieldIdExistence.page.xml"));
        assertEquals("В одном из полей объекта 'checkFieldIdExistence' не указан 'id'", exception.getMessage());
    }

    @Test
    void testInFieldIdExistence() {
        N2oMetadataValidationException exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/checkInFieldIdExistence.page.xml"));
        assertEquals("В одном из <in> полей операции 'create' объекта 'checkInFieldIdExistence' не указан 'id'", exception.getMessage());
    }


    @Test
    void testOutFieldIdExistence() {
        N2oMetadataValidationException exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/checkOutFieldIdExistence.page.xml"));
        assertEquals("В одном из <out> полей операции 'create' объекта 'checkOutFieldIdExistence' не указан 'id'", exception.getMessage());
    }

    @Test
    void testInFieldIdUnique() {
        N2oMetadataValidationException exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/checkInFieldIdUnique.page.xml"));
        assertEquals("Поле 'name' встречается более чем один раз в <in> операции 'create' объекта 'checkInFieldIdUnique'", exception.getMessage());
    }


    @Test
    void testOutFieldIdUnique() {
        N2oMetadataValidationException exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/checkOutFieldIdUnique.page.xml"));
        assertEquals("Поле 'id' встречается более чем один раз в <out> операции 'create' объекта 'checkOutFieldIdUnique'", exception.getMessage());
    }

    @Test
    void testValidationIdExistence() {
        N2oMetadataValidationException exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/validation/checkValidationIdExistence.page.xml"));
        assertEquals("В одной из валидаций объекта 'checkValidationIdExistence' не указан параметр 'id'", exception.getMessage());
    }

    @Test
    void testOperationValidationIdExistence() {
        N2oMetadataValidationException exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/validation/checkOperationValidationIdExistence.page.xml"));
        assertEquals("В одной из валидаций операции 'test' объекта 'checkOperationValidationIdExistence' не указан параметр 'id'", exception.getMessage());
    }

    @Test
    void testWhiteListNoValidation() {
        N2oMetadataValidationException exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/validation/checkWhiteListNoValidation.page.xml"));
        assertEquals("В валидации операции 'test' объекта 'checkWhiteListNoValidation' указан атрибут 'white-list', но сам объект не имеет валидаций", exception.getMessage());
    }

    @Test
    void testWhiteListValidationExistence() {
        N2oMetadataValidationException exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/validation/checkWhiteListValidationExistence.page.xml"));
        assertEquals("Атрибут 'white-list' операции 'testOperation' объекта 'checkWhiteListValidationExistence' ссылается на несуществующую валидацию 'test' объекта", exception.getMessage());
    }

    @Test
    void testMandatoryValidationFieldIdExistence() {
        N2oMetadataValidationException exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/validation/checkMandatoryValidationFieldIdExistence.page.xml"));
        assertEquals("В \"<mandatory>\" валидации 'test' объекта 'checkMandatoryValidationFieldIdExistence' необходимо указать атрибут 'field-id'", exception.getMessage());
    }

    @Test
    void testOperationIdExistence() {
        N2oMetadataValidationException exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/checkOperationIdExistence.page.xml"));
        assertEquals("В одной из операций объекта 'checkOperationIdExistence' не указан 'id'", exception.getMessage());
    }

    @Test
    void checkSwitchWithoutCases() {
        N2oMetadataValidationException exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/checkSwitchWithoutCases.object.xml"));
        assertEquals("В элементе \"<switch>\" поля 'name' отсутствует \"<case>\"", exception.getMessage());
    }

    @Test
    void checkSwitchWithEmptyValueInCases() {
        N2oMetadataValidationException exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/checkSwitchWithEmptyValueInCases.object.xml"));
        assertEquals("В \"<case>\" элемента \"<switch>\" поля 'name' атрибут 'value' пустой", exception.getMessage());
    }

    @Test
    void checkSwitchWithEmptyCase() {
        N2oMetadataValidationException exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/checkSwitchWithEmptyCase.object.xml"));
        assertEquals("В \"<case>\" элемента \"<switch>\" поля 'name' отсутствует тело", exception.getMessage());
    }

    @Test
    void testConditionBodyAndFileInObject() {
        N2oMetadataValidationException exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/validation/testConditionBodyAndFileInObject.object.xml"));
        assertEquals("Для валидации 'cond1' в элементе \"<condition>\" одновременно задано тело и атрибут 'file'",
                exception.getMessage());
    }

    @Test
    void testConditionBodyAndFileInOperation() {
        N2oMetadataValidationException exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/validation/testConditionBodyAndFileInOperation.object.xml"));
        assertEquals("Для валидации 'cond2' в элементе \"<condition>\" одновременно задано тело и атрибут 'file'",
                exception.getMessage());
    }

    @Test
    void testConditionBodyAndFileInWhiteList() {
        N2oMetadataValidationException exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/validation/testConditionBodyAndFileInWhiteList.object.xml"));
        assertEquals("Для валидации 'cond3' в элементе \"<condition>\" одновременно задано тело и атрибут 'file'",
                exception.getMessage());
    }

    @Test
    void testFailOutFieldIdExistence() {
        N2oMetadataValidationException exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/checkFailOutFieldIdExistence.page.xml"));
        assertEquals("В одном из <fail-out> полей операции 'register' объекта 'checkFailOutFieldIdExistence' не указан 'id'", exception.getMessage());
    }

    @Test
    void testMandatoryValidationFieldIdExistenceInOperation() {
        N2oMetadataValidationException exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/validation/testMandatoryValidationFieldIdExistence.page.xml"));
        assertEquals("В \"<mandatory>\" валидации 'requiredName' операции 'create' объекта 'testMandatoryValidationFieldIdExistence' необходимо указать атрибут 'field-id'", exception.getMessage());
    }

    @Test
    void testCheckForUniqueNestedFields() {
        N2oMetadataValidationException exception = assertThrows(
                N2oMetadataValidationException.class,
                () -> validate("net/n2oapp/framework/config/metadata/validation/object/checkForUniqueNestedFields.object.xml"));
        assertEquals("Поле 'name' встречается более чем один раз в объекте 'checkForUniqueNestedFields'",
                exception.getMessage());
    }
}
