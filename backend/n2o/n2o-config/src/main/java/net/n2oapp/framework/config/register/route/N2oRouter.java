package net.n2oapp.framework.config.register.route;

import net.n2oapp.framework.api.MetadataEnvironment;
import net.n2oapp.framework.api.metadata.Compiled;
import net.n2oapp.framework.api.metadata.compile.CompileContext;
import net.n2oapp.framework.api.metadata.meta.page.Page;
import net.n2oapp.framework.api.metadata.pipeline.ReadCompileTerminalPipeline;
import net.n2oapp.framework.api.register.route.MetadataRouter;
import net.n2oapp.framework.api.register.route.RouteInfoKey;
import net.n2oapp.framework.config.metadata.compile.N2oCompileProcessor;
import net.n2oapp.framework.config.metadata.compile.context.ApplicationContext;
import net.n2oapp.framework.config.metadata.compile.context.PageContext;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.PathMatcher;

import java.util.Map;

/**
 * Поиск по URL подходящего контекста для компиляции метаданных.
 */
public class N2oRouter implements MetadataRouter {
    public static final String ROOT_ROUTE = "/";
    private final MetadataEnvironment environment;
    private final ReadCompileTerminalPipeline<?> pipeline;
    private final PathMatcher pathMatcher = new AntPathMatcher();


    public N2oRouter(MetadataEnvironment environment,
                     ReadCompileTerminalPipeline<?> pipeline) {
        this.environment = environment;
        this.pipeline = pipeline;
    }

    /**
     * Поиск подходящего контекста по url и вычисление параметров запроса.
     *
     * @param url url для которого необходимо найти контекст
     * @return результат поиска
     */
    public <D extends Compiled> CompileContext<D, ?> get(String url, Class<D> compiledClass, Map<String, String[]> params) {
        url = url != null ? url : ROOT_ROUTE;
        CompileContext<D, ?> result = findRoute(url, compiledClass);
        if (result != null)
            return result;

        if (environment.getRouteRegister().synchronize()) {
            result = findRoute(url, compiledClass);
            if (result != null) return result;
        }

        tryToFindShallow(url, compiledClass, params);
        result = findRoute(url, compiledClass);
        if (result != null)
            return result;

        tryToFindDeep(url, params);
        result = findRoute(url, compiledClass);
        if (result == null) {
            tryToFindShallow(url, compiledClass, params);
            result = findRoute(url, compiledClass);
        }
        if (result != null)
            return result;

        throw new RouteNotFoundException(url);
    }

    /**
     * Найти контексты сборки метаданных по адресу и классу
     *
     * @param url           Адрес
     * @param compiledClass Класс собранной метаданной
     * @param <D>           Тип метаданной
     * @return Список найденных контекстов
     */
    @SuppressWarnings("unchecked")
    private <D extends Compiled> CompileContext<D, ?> findRoute(String url, Class<D> compiledClass) {
        for (Map.Entry<RouteInfoKey, CompileContext> routeEntry : environment.getRouteRegister()) {
            if (!compiledClass.isAssignableFrom(routeEntry.getValue().getCompiledClass()))
                continue;

            if (routeEntry.getValue() instanceof PageContext pageContext && pageContext.getSubRoutes() != null)
                for (String subRoute : pageContext.getSubRoutes().keySet())
                    if (pathMatcher.match(subRoute, url))
                        return routeEntry.getValue();

            if (pathMatcher.match(routeEntry.getKey().getUrlMatching(), url))
                return routeEntry.getValue();
        }
        return null;
    }

    /**
     * Попытка найти маршрут собирая страницу по этому маршруту
     *
     * @param url Часть маршрута
     */
    private <D extends Compiled> void tryToFindShallow(String url, Class<D> compiledClass, Map<String, String[]> params) {
        if (Page.class == compiledClass)
            return;
        CompileContext<Page, ?> result = findRoute(url, Page.class);
        if (result != null) {
            // warm up
            pipeline.get(result, new N2oCompileProcessor(environment, result, result.getParams(url, params)));
        }
    }


    /**
     * Попытка найти маршрут собирая метаданные его родителей
     *
     * @param url Часть маршрута
     */
    private void tryToFindDeep(String url, Map<String, String[]> params) {
        if (url.length() <= 1) {
            warmUpRootRoutes();
            return;
        }
        String subUrl = parentUrl(url);
        CompileContext<Page, ?> result = findParentContext(subUrl, params);
        if (result == null) return;
        if (result instanceof PageContext pageContext && pageContext.getSubRoutes() != null && pageContext.getSubRoutes().containsKey(subUrl)) {
            CompileContext<Page, ?> subContext = findRoute(pageContext.getSubRoutes().get(subUrl), Page.class);
            if (subContext != null)
                // warm up subPage
                pipeline.get(subContext, new N2oCompileProcessor(environment, subContext, subContext.getParams(url, params)));
        } else {
            // warm up
            pipeline.get(result, new N2oCompileProcessor(environment, result, result.getParams(url, params)));
        }
    }

    /**
     * Отрезать от url последний сегмент. Если после этого остаётся что-то больше корня,
     * вернуть этот префикс, иначе — корневой маршрут.
     */
    private String parentUrl(String url) {
        int lastSlash = url.endsWith(ROOT_ROUTE)
                ? url.substring(0, url.length() - 1).lastIndexOf(ROOT_ROUTE)
                : url.lastIndexOf(ROOT_ROUTE);
        return lastSlash > 0 ? url.substring(0, lastSlash + 1) : ROOT_ROUTE;
    }

    /**
     * Найти контекст родительского маршрута
     */
    private CompileContext<Page, ?> findParentContext(String subUrl, Map<String, String[]> params) {
        CompileContext<Page, ?> result = findRouteWithTrailingSlash(subUrl);
        if (result != null)
            return result;
        tryToFindDeep(subUrl, params);
        return findRouteWithTrailingSlash(subUrl);
    }

    /**
     * Найти маршрут по url, при неудаче — с добавленным завершающим слэшем.
     */
    private CompileContext<Page, ?> findRouteWithTrailingSlash(String subUrl) {
        CompileContext<Page, ?> result = findRoute(subUrl, Page.class);
        if (result == null && !subUrl.endsWith(ROOT_ROUTE))
            result = findRoute(subUrl + ROOT_ROUTE, Page.class);
        return result;
    }

    /**
     * Прогрев сборки приложения и регистрация корневых маршрутов
     */
    private void warmUpRootRoutes() {
        String applicationId = environment.getSystemProperties().getProperty("n2o.application.id", String.class);
        String welcomePageId = environment.getSystemProperties().getProperty("n2o.homepage.id", String.class);
        // необходимо чтобы зарегистрировать рутовые страницы в RouteRegister
        if (applicationId != null && !applicationId.isEmpty()) {
            pipeline.get(new ApplicationContext(applicationId));
        } else if (welcomePageId != null && !welcomePageId.isEmpty()) {
            pipeline.get(new PageContext(welcomePageId, "/"));
        }
    }

}
