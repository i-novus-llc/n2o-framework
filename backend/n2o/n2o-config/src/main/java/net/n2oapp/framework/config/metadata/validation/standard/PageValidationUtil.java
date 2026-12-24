package net.n2oapp.framework.config.metadata.validation.standard;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.n2oapp.framework.api.metadata.N2oAbstractDatasource;
import net.n2oapp.framework.api.metadata.compile.SourceProcessor;
import net.n2oapp.framework.api.metadata.global.view.widget.N2oWidget;
import net.n2oapp.framework.config.metadata.compile.datasource.ValidatorDataSourcesScope;

import java.util.List;

import static java.util.Objects.nonNull;

/**
 * Утилита для проверки метаданных страниц
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PageValidationUtil {

    public static ValidatorDataSourcesScope createDataSourcesScope(N2oAbstractDatasource[] datasources, SourceProcessor p) {
        ValidatorDataSourcesScope scope = new ValidatorDataSourcesScope();
        p.safeStreamOf(datasources)
                .filter(datasource -> nonNull(datasource.getId()))
                .forEach(datasource -> scope.put(datasource.getId(), datasource));
        return scope;
    }

    public static void fillDatasourceIdsScopeByInlineDatasource(List<N2oWidget> widgets, ValidatorDatasourceIdsScope datasourceIdsScope, SourceProcessor p) {
        p.safeStreamOf(widgets)
                .filter(widget -> widget.getDatasourceId() == null)
                .forEach(widget -> datasourceIdsScope.add(
                        nonNull(widget.getDatasource()) && nonNull(widget.getDatasource().getId()) ?
                                widget.getDatasource().getId() : widget.getId()));
    }

    public static void fillDataSourcesScopeByInlineDatasource(List<N2oWidget> widgets, ValidatorDataSourcesScope dataSourcesScope, SourceProcessor p) {
        p.safeStreamOf(widgets)
                .filter(widget -> widget.getDatasourceId() == null)
                .filter(widget -> nonNull(widget.getDatasource()))
                .forEach(widget -> {
                    String id = nonNull(widget.getDatasource().getId())
                            ? widget.getDatasource().getId()
                            : widget.getId();
                    dataSourcesScope.put(id, widget.getDatasource());
                });
    }
}
