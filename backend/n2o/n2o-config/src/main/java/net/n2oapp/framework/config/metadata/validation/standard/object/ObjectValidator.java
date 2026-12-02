package net.n2oapp.framework.config.metadata.validation.standard.object;

import net.n2oapp.framework.api.metadata.Source;
import net.n2oapp.framework.api.metadata.aware.SourceClassAware;
import net.n2oapp.framework.api.metadata.compile.SourceProcessor;
import net.n2oapp.framework.api.metadata.global.dao.object.AbstractParameter;
import net.n2oapp.framework.api.metadata.global.dao.object.N2oObject;
import net.n2oapp.framework.api.metadata.global.dao.object.field.ObjectReferenceField;
import net.n2oapp.framework.api.metadata.global.dao.object.field.ObjectSimpleField;
import net.n2oapp.framework.api.metadata.global.dao.validation.N2oConditionValidation;
import net.n2oapp.framework.api.metadata.global.dao.validation.N2oInvocationValidation;
import net.n2oapp.framework.api.metadata.global.dao.validation.N2oMandatoryValidation;
import net.n2oapp.framework.api.metadata.global.dao.validation.N2oValidation;
import net.n2oapp.framework.api.metadata.validate.SourceValidator;
import net.n2oapp.framework.api.metadata.validation.exception.N2oMetadataValidationException;
import net.n2oapp.framework.config.metadata.compile.InvocationScope;
import net.n2oapp.framework.config.metadata.validation.standard.ValidationUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

import static net.n2oapp.framework.config.metadata.validation.standard.ValidationUtils.checkSimpleFieldSwitchCase;
import static net.n2oapp.framework.config.metadata.validation.standard.ValidationUtils.getIdOrEmptyString;

/**
 * Валидатор объекта
 */
@Component
public class ObjectValidator implements SourceValidator<N2oObject>, SourceClassAware {

    @Override
    public Class<? extends Source> getSourceClass() {
        return N2oObject.class;
    }

    @Override
    public void validate(N2oObject object, SourceProcessor p) {
        if (!ArrayUtils.isEmpty(object.getObjectFields())) {
            p.safeStreamOf(object.getObjectFields()).forEach(field ->
                    checkFieldIdExistence(field, p, String.format("В одном из полей объекта %s не указан 'id'",
                            getIdOrEmptyString(object.getId()))));
        }

        checkForUniqueFields(object.getObjectFields(), p,
                String.format("Поле '%s' встречается более чем один раз в объекте %s", "%s",
                        getIdOrEmptyString(object.getId())));
        p.checkIdsUnique(object.getOperations(),
                String.format("Операция '%s' встречается более чем один раз в объекте %s", "%s",
                        getIdOrEmptyString(object.getId())));
        p.checkIdsUnique(object.getN2oValidations(),
                String.format("Валидация '%s' встречается более чем один раз в объекте %s", "%s",
                        getIdOrEmptyString(object.getId())));

        p.safeStreamOf(object.getOperations())
                .forEach(operation -> validateOperation(object, operation, p));

        if (object.getN2oValidations() != null)
            p.safeStreamOf(object.getN2oValidations()).forEach(validation -> {
                p.checkIdExistence(validation,
                        String.format("В одной из валидаций объекта %s не указан параметр 'id'",
                                getIdOrEmptyString(object.getId())));
                if (validation instanceof N2oMandatoryValidation && validation.getFieldId() == null)
                    throw new N2oMetadataValidationException(
                            String.format("В \"<mandatory>\" валидации %s объекта %s необходимо указать атрибут 'field-id'",
                                    getIdOrEmptyString(validation.getId()),
                                    getIdOrEmptyString(object.getId())));

                validateConditionFile(validation);

                if (validation instanceof N2oInvocationValidation invocationValidation) {
                    InvocationScope scope = new InvocationScope();
                    scope.setObjectId(object.getId());
                    scope.setValidationId(validation.getId());
                    p.validate(invocationValidation.getN2oInvocation(), scope);
                }
            });
    }

    /**
     * Валидация операции объекта
     *
     * @param object    Исходная metadata объекта
     * @param operation Операция текущего объекта
     * @param p         Процессор исходных метаданных
     */
    private void validateOperation(N2oObject object, N2oObject.Operation operation, SourceProcessor p) {
        if (operation.getId() == null)
            throw new N2oMetadataValidationException(
                    String.format("В одной из операций объекта %s не указан 'id'",
                            getIdOrEmptyString(object.getId())));

        validateOperationInOutFields(object, operation, p);

        if (operation.getInvocation() != null) {
            InvocationScope scope = new InvocationScope();
            scope.setObjectId(object.getId());
            scope.setOperationId(operation.getId());
            p.validate(operation.getInvocation(), scope);
        }

        validateOperationValidations(object, operation, p);
    }

    private void validateOperationInOutFields(N2oObject object, N2oObject.Operation operation, SourceProcessor p) {
        if (operation.getInFields() != null) {
            p.safeStreamOf(operation.getInFields()).forEach(field ->
                    checkFieldIdExistence(field, p,
                            String.format("В одном из <in> полей операции %s объекта %s не указан 'id'",
                                    getIdOrEmptyString(operation.getId()),
                                    getIdOrEmptyString(object.getId()))));
            checkSwitchCase(operation.getInFields());
        }
        if (operation.getOutFields() != null) {
            p.safeStreamOf(operation.getOutFields()).forEach(field ->
                    checkFieldIdExistence(field, p,
                            String.format("В одном из <out> полей операции %s объекта %s не указан 'id'",
                                    getIdOrEmptyString(operation.getId()),
                                    getIdOrEmptyString(object.getId()))));
            checkSwitchCase(operation.getOutFields());
        }
        if (operation.getFailOutFields() != null) {
            p.safeStreamOf(operation.getFailOutFields()).forEach(field ->
                    checkFieldIdExistence(field, p,
                            String.format("В одном из <fail-out> полей операции %s объекта %s не указан 'id'",
                                    getIdOrEmptyString(operation.getId()),
                                    getIdOrEmptyString(object.getId()))));
            checkSwitchCase(operation.getFailOutFields());
        }
        checkForUniqueFields(operation.getInFields(), p,
                String.format("Поле '%s' встречается более чем один раз в <in> операции %s объекта %s", "%s",
                        getIdOrEmptyString(operation.getId()),
                        getIdOrEmptyString(object.getId())));
        checkForUniqueFields(operation.getOutFields(), p,
                String.format("Поле '%s' встречается более чем один раз в <out> операции %s объекта %s", "%s",
                        getIdOrEmptyString(operation.getId()),
                        getIdOrEmptyString(object.getId())));
    }

    private void validateOperationValidations(N2oObject object, N2oObject.Operation operation,
                                              SourceProcessor p) {
        if (operation.getValidations() == null)
            return;
        if (operation.getValidations().getWhiteList() != null)
            checkValidationWhiteList(object, operation, p);
        p.safeStreamOf(operation.getValidations().getInlineValidations())
                .forEach(validation -> {
                    p.checkIdExistence(validation, String.format("В одной из валидаций операции %s объекта %s не указан параметр 'id'",
                            getIdOrEmptyString(operation.getId()),
                            getIdOrEmptyString(object.getId())));

                    if (validation instanceof N2oMandatoryValidation && validation.getFieldId() == null)
                        throw new N2oMetadataValidationException(
                                String.format("В \"<mandatory>\" валидации %s операции %s объекта %s необходимо указать атрибут 'field-id'",
                                        getIdOrEmptyString(validation.getId()),
                                        getIdOrEmptyString(operation.getId()),
                                        getIdOrEmptyString(object.getId())));

                    validateConditionFile(validation);
                    if (validation instanceof N2oInvocationValidation invocationValidation) {
                        InvocationScope scope = new InvocationScope();
                        scope.setObjectId(object.getId());
                        scope.setOperationId(operation.getId());
                        scope.setValidationId(validation.getId());
                        p.validate(invocationValidation.getN2oInvocation(), scope);
                    }
                });
        p.safeStreamOf(operation.getValidations().getInlineValidations())
                .forEach(validation -> validationSideIsNotClient(object.getId(), operation, validation));
    }

    private void checkSwitchCase(AbstractParameter[] fields) {
        if (fields == null)
            return;
        for (AbstractParameter field : fields) {
            if (field instanceof ObjectReferenceField refField) {
                checkSwitchCase(refField.getFields());
            } else if (field instanceof ObjectSimpleField simpleField && simpleField.getN2oSwitch() != null) {
                checkSimpleFieldSwitchCase(simpleField.getN2oSwitch().getCases(), field.getId());
            }
        }
    }

    /**
     * Проверка атрибута side в валидации операции
     *
     * @param objectId  Идентификатор текущего объекта
     * @param operation Операция текущего объекта
     */
    private void validationSideIsNotClient(String objectId, N2oObject.Operation operation, N2oValidation validation) {
        if (validation.getSide() != null && validation.getSide().contains("client"))
            throw new N2oMetadataValidationException(
                    String.format("Атрибут 'side' валидации %s операции %s объекта %s не может иметь значение 'client'",
                            getIdOrEmptyString(validation.getId()),
                            getIdOrEmptyString(operation.getId()),
                            getIdOrEmptyString(objectId)));
    }

    /**
     * Проверка атрибута white-list в валидации операции
     *
     * @param object    Исходная metadata объекта
     * @param operation Исходная metadata операции
     * @param p         Процессор исходных метаданных
     */
    private void checkValidationWhiteList(N2oObject object, N2oObject.Operation operation, SourceProcessor p) {
        if (object.getN2oValidations() == null)
            throw new N2oMetadataValidationException(
                    String.format("В валидации операции %s объекта %s указан атрибут 'white-list', но сам объект не имеет валидаций",
                            getIdOrEmptyString(operation.getId()),
                            getIdOrEmptyString(object.getId())));

        Map<String, N2oValidation> validations = new HashMap<>();
        p.safeStreamOf(object.getN2oValidations()).forEach(v -> validations.put(v.getId(), v));
        p.safeStreamOf(operation.getValidations().getWhiteList()).forEach(val -> {
            if (!validations.containsKey(val))
                throw new N2oMetadataValidationException(
                        String.format("Атрибут 'white-list' операции %s объекта %s ссылается на несуществующую валидацию %s объекта",
                                getIdOrEmptyString(operation.getId()),
                                getIdOrEmptyString(object.getId()),
                                getIdOrEmptyString(val)));

            N2oValidation validation = validations.get(val);
            validateConditionFile(validation);
            validationSideIsNotClient(object.getId(), operation, validation);
        });
    }

    /**
     * Проверка полей на наличие id
     *
     * @param field   Исходная metadata поля
     * @param p       Процессор исходных метаданных
     * @param message Сообщение об ошибке
     */
    public static void checkFieldIdExistence(AbstractParameter field, SourceProcessor p, String message) {
        if (field instanceof ObjectReferenceField refField)
            p.safeStreamOf(refField.getFields())
                    .forEach(childField -> checkFieldIdExistence(childField, p, message));
        p.checkIdExistence(field, message);
    }

    private void validateConditionFile(N2oValidation validation) {
        if (validation instanceof N2oConditionValidation condition)
            ValidationUtils.checkBodyOrFile("<condition>", condition.getExpression(), condition.getFile(),
                    "валидации " + getIdOrEmptyString(condition.getId()));
    }

    /**
     * Проверка уникальности 'id' полей, включая вложенные в {@link ObjectReferenceField}
     * (теги {@code <reference>} и {@code <list>}).
     *
     * @param fields           поля
     * @param p                процессор исходных метаданных
     * @param messageTemplate  шаблон сообщения с одним {@code %s} для id дубликата
     */
    private void checkForUniqueFields(AbstractParameter[] fields, SourceProcessor p, String messageTemplate) {
        if (fields == null)
            return;
        p.checkIdsUnique(fields, messageTemplate);
        for (AbstractParameter field : fields) {
            if (field instanceof ObjectReferenceField refField)
                checkForUniqueFields(refField.getFields(), p, messageTemplate);
        }
    }
}