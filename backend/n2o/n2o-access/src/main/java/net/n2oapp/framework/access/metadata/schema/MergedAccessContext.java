package net.n2oapp.framework.access.metadata.schema;

import lombok.Getter;
import net.n2oapp.framework.api.metadata.compile.BindProcessor;

import java.util.List;

/**
 * Контекст объединённой схемы доступа с отдельным идентификатором для кеширования.
 * Конвейер считывает первую схему, остальные загружаются при компиляции.
 */
@Getter
public class MergedAccessContext extends AccessContext {
    private final List<String> schemaIds;

    public MergedAccessContext(List<String> schemaIds) {
        super("merged-access:" + String.join(",", schemaIds));
        this.schemaIds = List.copyOf(schemaIds);
    }

    @Override
    public String getSourceId(BindProcessor p) {
        return schemaIds.getFirst();
    }
}
