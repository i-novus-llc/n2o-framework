package net.n2oapp.framework.api.metadata.compile;

import net.n2oapp.framework.api.metadata.Compiled;
import net.n2oapp.framework.api.metadata.Source;
import net.n2oapp.framework.api.metadata.SourceMetadata;
import net.n2oapp.framework.api.metadata.aware.ExtensionAttributesAware;

import java.io.Serializable;
import java.util.Map;

/**
 * Процессор сборки метаданных
 */
public interface CompileProcessor {

    /**
     * Собрать объект
     *
     * @param source  Исходный объект
     * @param context Контекст сборки
     * @param scopes  Объекты, влияющие на последующую сборку. Должны быть разных классов.
     * @param <S>     Тип исходного объекта
     * @param <D>     Тип собранного объекта
     * @return Собранный объект
     */
    <D extends Compiled, S> D compile(S source, CompileContext<?, ?> context, Object... scopes);

    /**
     * Собрать дополнительные атрибуты
     *
     * @param source исходный объект с атрибутами
     * @return собранные атрибуты
     */
    Map<String, Object> mapAttributes(ExtensionAttributesAware source);

    /**
     * Собрать дополнительные атрибуты и превратить текст с ссылками в значениях в JS код
     *
     * @param source исходный объект с атрибутами
     * @return собранные атрибуты
     */
    Map<String, Object> mapAndResolveAttributes(ExtensionAttributesAware source);

    /**
     * Получить метаданную, оказывающую влияние на сборку
     *
     * @param scopeClass Класс метаданной
     * @param <D>        Тип скоупа
     * @return Метаданная, оказывающая влияние на сборку, или null
     */
    <D> D getScope(Class<D> scopeClass);

    /**
     * Получить собранный объект по идентификатору
     *
     * @param context Контекст сборки
     * @param <D>     Тип собранного объекта
     * @return Собранный объект
     */
    <D extends Compiled> D getCompiled(CompileContext<D, ?> context);

    /**
     * Получить исходный объект по идентификатору
     *
     * @param id          Идентификатор
     * @param sourceClass Класс исходного объекта
     * @param <S>         Тип исходного объекта
     * @return Исходный объект
     */
    <S extends SourceMetadata> S getSource(String id, Class<S> sourceClass);

    /**
     * Получить исходный объект по идентификатору
     *
     * @param id          Идентификатор
     * @param sourceClass Класс исходного объекта
     * @param <S>         Тип исходного объекта
     * @param processor   Процессор исходных метаданных
     * @return Исходный объект
     */
    <S extends SourceMetadata> S getSource(String id, Class<S> sourceClass, CompileProcessor processor);

    /**
     * Зарегистрировать новый маршрут метаданных под контекст
     *
     * @param context Контекст сборки
     */
    <D extends Compiled> void addRoute(CompileContext<D, ?> context);

    /**
     * Зарегистрировать новый маршрут метаданных под контекст
     *
     * @param route   Шаблон URL
     * @param context Контекст сборки
     */
    <D extends Compiled> void addRoute(String route, CompileContext<D, ?> context);

    /**
     * Получить контекст по маршруту
     *
     * @param route         Шаблон URL
     * @param compiledClass Класс собранной метаданной
     * @param contextClass  Класс контекста сборки
     * @param <D>           Тип собранной метаданной
     * @param <C>           Тип контекста сборки
     * @return Контекст сборки или null, если не найден
     */
    <D extends Compiled, C extends CompileContext<D, ?>> C getRoute(String route, Class<D> compiledClass,
                                                                    Class<C> contextClass);


    /**
     * Заменить плейсхолдер на значение и конвертировать в класс
     *
     * @param placeholder Плейсхолдер
     * @param <T>         Тип значения
     * @return Значение
     */
    <T> T resolve(String placeholder, Class<T> clazz);

    /**
     * Заменить плейсхолдер на значение конвертировать по домену
     *
     * @param placeholder значение для конвертации
     * @param domain      Домен значения
     * @return значение
     */
    Object resolve(String placeholder, String domain);

    /**
     * Заменить плейсхолдер на значение и конвертировать с автоподбором типа
     *
     * @param placeholder значение для конвертации
     * @return значение
     */
    Object resolve(String placeholder);

    /**
     * Превратить текст с ссылками в JS код
     *
     * @param text  Текст
     * @param clazz Тип значения, если это не JS код
     * @return JS код или объект типа clazz
     */
    Serializable resolveJS(String text, Class<? extends Serializable> clazz);

    /**
     * Превратить текст с ссылками в JS код
     *
     * @param text Текст
     * @return JS код или исходная строка
     */
    default String resolveJS(String text) {
        return (String) resolveJS(text, String.class);
    }

    /**
     * Получить локализованное сообщение по коду и аргументам
     *
     * @param messageCode Код сообщения
     * @param arguments   Аргументы сообщения
     * @return Локализованное сообщение
     */
    String getMessage(String messageCode, Object... arguments);

    /**
     * Заменить свойства исходной метаданной значениями перекрывающей метаданной, если они не пусты
     *
     * @param ref   Перекрывающая метаданная
     * @param source  Исходная метаданная
     * @param <S>      Тип значения
     * @return Исходная метаданная с перекрытыми свойствами
     */
    <S extends Source> S merge(S ref, S source);

    /**
     * Получить содержимое файла
     *
     * @param fileUri расположение файла
     * @return Содержимое файла
     */
    String getExternalFile(String fileUri);
}
