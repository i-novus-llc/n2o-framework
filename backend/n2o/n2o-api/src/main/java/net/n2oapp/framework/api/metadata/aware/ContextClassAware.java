package net.n2oapp.framework.api.metadata.aware;

import net.n2oapp.framework.api.metadata.compile.CompileContext;

/**
 * Знание о классе контекста сборки метаданной
 *
 * @param <C> тип контекста сборки
 */
public interface ContextClassAware<C extends CompileContext<?, ?>> {
    Class<C> getContextClass();
}
