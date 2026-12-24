package net.n2oapp.framework.config.metadata.validation.standard.control;

import net.n2oapp.framework.api.StringUtils;
import net.n2oapp.framework.api.metadata.Source;
import net.n2oapp.framework.api.metadata.aware.N2oFileAware;
import net.n2oapp.framework.api.metadata.aware.SourceClassAware;
import net.n2oapp.framework.api.metadata.compile.SourceProcessor;
import net.n2oapp.framework.api.metadata.control.N2oField;
import net.n2oapp.framework.api.metadata.control.N2oListField;
import net.n2oapp.framework.api.metadata.control.interval.N2oSimpleIntervalField;
import net.n2oapp.framework.api.metadata.global.dao.validation.N2oConditionValidation;
import net.n2oapp.framework.api.metadata.global.dao.validation.N2oValidation;
import net.n2oapp.framework.api.metadata.global.view.page.datasource.N2oStandardDatasource;
import net.n2oapp.framework.api.metadata.validate.SourceValidator;
import net.n2oapp.framework.api.metadata.validation.exception.N2oMetadataValidationException;
import net.n2oapp.framework.config.metadata.compile.datasource.ValidatorDataSourcesScope;
import net.n2oapp.framework.config.metadata.compile.widget.WidgetScope;
import net.n2oapp.framework.config.metadata.validation.standard.ValidationUtils;
import net.n2oapp.framework.config.metadata.validation.standard.widget.FieldsScope;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

import static net.n2oapp.framework.config.metadata.validation.standard.ValidationUtils.checkId;

/**
 * Валидатор поля
 */
@Component
public class FieldValidator implements SourceValidator<N2oField>, SourceClassAware {

    @Override
    public void validate(N2oField source, SourceProcessor p) {
        checkId(source, p);
        WidgetScope widgetScope = p.getScope(WidgetScope.class);
        if (p.getScope(FieldsScope.class) != null && source.getId() != null) {
            FieldsScope scope = p.getScope(FieldsScope.class);
            Boolean sameFieldIdHasDependency = scope.get(source.getId());
            if (sameFieldIdHasDependency != null && (sameFieldIdHasDependency || source.getDependencies() != null))
                throw new N2oMetadataValidationException(
                        String.format("Поле %s встречается более одного раза",
                                ValidationUtils.getIdOrEmptyString(source.getId())));
            scope.put(source.getId(), source.getDependencies() != null);
        }
        checkDefaultValues(source);
        checkDependencies(source, p);
        checkRefDatasource(source, p);
        checkInlineConditions(source);
        if (widgetScope != null)
            checkWhiteListValidation(source, widgetScope, p);
        if (source.getToolbar() != null)
            p.safeStreamOf(source.getToolbar().getItems()).forEach(p::validate);

        checkEmptyToolbar(source);
    }

    private static void checkEmptyToolbar(N2oField source) {
        if (source.getToolbar() != null
                && source.getToolbar().getItems() == null)
            throw new N2oMetadataValidationException(
                    String.format("Не заданы элементы или атрибут 'generate' в тулбаре поля %s",
                            ValidationUtils.getIdOrEmptyString(source.getId())));
    }

    /**
     * Если в поле указаны ссылки на другой виджет, то значение по умолчанию обязательно должно быть ссылкой
     *
     * @param source Поле
     */
    private void checkDefaultValues(N2oField source) {
        if ((source.getRefDatasourceId() != null || source.getRefModel() != null)
                && source.getRefFieldId() == null) {
            if (source instanceof N2oListField list) {
                checkListFieldDefaultValues(list);
            } else if (source instanceof N2oSimpleIntervalField interval) {
                if (interval.getBegin() == null && interval.getEnd() == null)
                    throw new N2oMetadataValidationException(
                            String.format("У поля %s 'default-value' не задан", ValidationUtils.getIdOrEmptyString(source.getId())));
                if (!StringUtils.isLink(interval.getBegin()) && !StringUtils.isLink(interval.getEnd()))
                    throw new N2oMetadataValidationException(
                            String.format("У поля %s 'default-value' не является ссылкой", ValidationUtils.getIdOrEmptyString(source.getId())));
            } else if (!StringUtils.isLink(source.getDefaultValue())) {
                throw new N2oMetadataValidationException(
                        String.format("У поля %s атрибут 'default-value' не является ссылкой или не задан: '%s'",
                                ValidationUtils.getIdOrEmptyString(source.getId()), source.getDefaultValue()));
            }
        }
    }

    /**
     * Проверка значений по умолчанию спискового поля
     *
     * @param list Списковое поле
     */
    private void checkListFieldDefaultValues(N2oListField list) {
        if (list.getDefValue() != null && list.getDefValue().values().stream().filter(StringUtils::isLink).findFirst().isEmpty())
            throw new N2oMetadataValidationException(
                    String.format("У поля %s 'default-value' не является ссылкой", ValidationUtils.getIdOrEmptyString(list.getId())));
    }

    /**
     * Проверка зависимостей поля
     *
     * @param source Поле
     * @param p      Процессор исходных метаданных
     */
    private void checkDependencies(N2oField source, SourceProcessor p) {
        if (source.getDependencies() == null) {
            return;
        }
        Set<Class<?>> dependencyClasses = new HashSet<>();
        for (N2oField.Dependency dependency : source.getDependencies()) {
            if (!N2oField.SetValueDependency.class.equals(dependency.getClass()) &&
                    !dependencyClasses.add(dependency.getClass()))
                throw new N2oMetadataValidationException(
                        String.format("В поле %s повторяются зависимости одного типа", ValidationUtils.getIdOrEmptyString(source.getId())));

            if (dependency instanceof N2oFileAware fileAware) {
                ValidationUtils.checkBodyOrFile(getDependencyTag(dependency),
                        dependency.getValue(), fileAware.getFile(),
                        "поля " + ValidationUtils.getIdOrEmptyString(source.getId()));
            }

            if (dependency instanceof N2oField.FetchValueDependency fetchValue) {
                if (fetchValue.getQueryId() == null || fetchValue.getQueryId().isBlank()) {
                    throw new N2oMetadataValidationException(
                            String.format("В поле %s для элемента \"<fetch-value>\" не задан обязательный атрибут 'query-id'",
                                    ValidationUtils.getIdOrEmptyString(source.getId())));
                }
                ValidationUtils.checkQueryExists(fetchValue.getQueryId(),
                        String.format("Элемент \"<fetch-value>\" поля %s", ValidationUtils.getIdOrEmptyString(source.getId())), p);
            }
        }
    }

    /**
     * Проверка существования ссылки на источник данных поля
     *
     * @param source Поле
     */
    private void checkRefDatasource(N2oField source, SourceProcessor p) {
        if (source.getRefDatasourceId() != null) {
            ValidationUtils.checkDatasourceExistence(source.getRefDatasourceId(), p,
                    String.format("В ссылке на источник данных поля %s содержится несуществующий источник данных '%s'",
                            ValidationUtils.getIdOrEmptyString(source.getId()), source.getRefDatasourceId()));
        }
    }

    /**
     * Проверка наличия ссылки на корректный источник данных у виджета при наличии white-list валидации на поле
     *
     * @param source      Поле с white-list валидацией
     * @param widgetScope Скоуп виджета, в котором находится поле
     * @param p           Процессор исходных метаданных
     */
    private void checkWhiteListValidation(N2oField source, WidgetScope widgetScope, SourceProcessor p) {
        N2oField.Validations validations = source.getValidations();
        if (validations != null && validations.getWhiteList() != null) {
            if (widgetScope.getInLineDatasource() != null) {
                checkInlineDatasource(source, widgetScope);
                return;
            }
            checkDatasource(source, widgetScope, p);
        }
    }

    /**
     * Проверка внутреннего источника данных у виджета, в котором находится поле
     *
     * @param source      Поле
     * @param widgetScope Скоуп виджета, в котором находится поле
     */
    private void checkInlineDatasource(N2oField source, WidgetScope widgetScope) {
        checkDatasourceObject(source, widgetScope.getInLineDatasource(), widgetScope);
    }

    /**
     * Проверка наличия ссылки на источник данных у виджета, в котором находится поле
     *
     * @param source      Поле
     * @param widgetScope Скоуп виджета, в котором находится поле
     * @param p           Процессор исходных метаданных
     */
    private void checkDatasource(N2oField source, WidgetScope widgetScope, SourceProcessor p) {
        if (widgetScope.getDatasourceId() == null)
            throw new N2oMetadataValidationException(
                    String.format("Для компиляции поля %s необходимо указать атрибут 'datasource' или ввести внутренний источник данных виджета %s",
                            ValidationUtils.getIdOrEmptyString(source.getId()),
                            ValidationUtils.getIdOrEmptyString(widgetScope.getWidgetId()))
            );
        ValidatorDataSourcesScope dataSourcesScope = p.getScope(ValidatorDataSourcesScope.class);
        if (dataSourcesScope != null && dataSourcesScope.get(widgetScope.getDatasourceId()) instanceof N2oStandardDatasource standardDatasource)
            checkDatasourceObject(source, standardDatasource, widgetScope);
    }

    /**
     * Проверка наличия атрибута object у указанного в виджете источника данных
     *
     * @param source      Поле
     * @param datasource  Источник данных
     * @param widgetScope Скоуп виджета, в котором находится поле
     */
    private void checkDatasourceObject(N2oField source, N2oStandardDatasource datasource, WidgetScope widgetScope) {
        if (datasource.getObjectId() == null)
            throw new N2oMetadataValidationException(
                    String.format("Для компиляции поля %s виджета %s необходимо указать объект источника данных %s",
                            ValidationUtils.getIdOrEmptyString(source.getId()),
                            ValidationUtils.getIdOrEmptyString(widgetScope.getWidgetId()),
                            ValidationUtils.getIdOrEmptyString(datasource.getId())));
    }

    private static String getDependencyTag(N2oField.Dependency dependency) {
        return switch (dependency) {
            case N2oField.EnablingDependency ignored -> "<enabling>";
            case N2oField.VisibilityDependency ignored -> "<visibility>";
            case N2oField.RequiringDependency ignored -> "<requiring>";
            case N2oField.SetValueDependency ignored -> "<set-value>";
            case N2oField.ResetDependency ignored -> "<reset>";
            default -> dependency.getClass().getSimpleName();
        };
    }

    /**
     * Проверка валидаций <condition> внутри поля на одновременное наличие тела и file
     *
     * @param source Поле
     */
    private void checkInlineConditions(N2oField source) {
        if (source.getValidations() == null || source.getValidations().getInlineValidations() == null)
            return;

        for (N2oValidation validation : source.getValidations().getInlineValidations()) {
            if (validation instanceof N2oConditionValidation condition) {
                ValidationUtils.checkBodyOrFile("<condition>", condition.getExpression(), condition.getFile(),
                        "валидации " + ValidationUtils.getIdOrEmptyString(condition.getId())
                                + " поля " + ValidationUtils.getIdOrEmptyString(source.getId()));
            }
        }
    }

    @Override
    public Class<? extends Source> getSourceClass() {
        return N2oField.class;
    }
}