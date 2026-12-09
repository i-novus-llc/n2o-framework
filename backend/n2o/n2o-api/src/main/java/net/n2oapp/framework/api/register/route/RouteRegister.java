package net.n2oapp.framework.api.register.route;

import net.n2oapp.framework.api.metadata.Compiled;
import net.n2oapp.framework.api.metadata.compile.CompileContext;

import java.util.Map;

/**
 * Реестр URL адресов метаданных
 */
public interface RouteRegister extends Iterable<Map.Entry<RouteInfoKey, CompileContext>> {

    /**
     * Регистрация URL адреса метаданной
     *
     * @param urlPattern Шаблон URl адреса метаданной
     * @param context    Контекст сборки метаданной
     */
    void addRoute(String urlPattern, CompileContext<? extends Compiled, ?> context);

    /**
     * Получение контекста по URL адресу
     *
     * @param urlPattern    Шаблон URL адреса метаданной
     * @param compiledClass Класс собранной метаданной
     * @param contextClass  Класс контекста сборки
     * @param <D>           Тип собранной метаданной
     * @param <C>           Тип контекста сборки
     * @return Контекст сборки метаданной или null, если не найден
     * @throws ClassCastException Если найденный контекст несовместим с contextClass
     */
    <D extends Compiled, C extends CompileContext<D, ?>> C get(String urlPattern, Class<D> compiledClass,
                                                               Class<C> contextClass);

    /**
     * Удаление информации об адресах метаданных
     */
    void clearAll();

    /**
     * Синхронизация с репозиторием
     *
     * @return true, если появились новые данные
     */
    default boolean synchronize() {
        return false;
    }
}
