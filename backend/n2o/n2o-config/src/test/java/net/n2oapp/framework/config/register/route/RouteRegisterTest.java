package net.n2oapp.framework.config.register.route;

import net.n2oapp.framework.api.metadata.compile.CompileContext;
import net.n2oapp.framework.api.metadata.meta.page.Page;
import net.n2oapp.framework.api.register.route.RouteInfoKey;
import net.n2oapp.framework.api.register.route.RouteRegister;
import net.n2oapp.framework.config.metadata.compile.context.ModalPageContext;
import net.n2oapp.framework.config.metadata.compile.context.PageContext;
import net.n2oapp.framework.config.register.ConfigRepository;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Проверка добавления и удаления элементов из RouteRegister
 */
class RouteRegisterTest {

    @Test
    void testAddRoute() {
        RouteRegister register = getRegister();
        register.addRoute("/p/w", new MockCompileContext<>("/p/w", "pW", null, Page.class));
        register.addRoute("/p/w/c/b", new MockCompileContext<>("/p/w/c/b", "pWcB", null, Page.class));
        register.addRoute("/p/w/c", new MockCompileContext<>("/p/w/c", "pWc", null, Page.class));
        String[] sortedUrl = new String[]{"/p/w/c/b", "/p/w/c", "/p/w"};
        Iterator<Map.Entry<RouteInfoKey, CompileContext>> iter = register.iterator();
        for (int i = 0; iter.hasNext(); i++) {
            Map.Entry<RouteInfoKey, CompileContext> info = iter.next();
            assertEquals(sortedUrl[i], info.getKey().getUrlMatching());
        }
    }

    @Test
    void testGetRoute() {
        RouteRegister register = getRegister();
        PageContext context = new PageContext("page");
        register.addRoute("/p/:id", context);

        assertSame(context, register.get("/p/*", Page.class, PageContext.class));
        assertNull(register.get("/missing", Page.class, PageContext.class));
        assertThrows(ClassCastException.class, () -> register.get("/p/*", Page.class, ModalPageContext.class));
    }

    @Test
    void testRootRoute() {
        RouteRegister register = getRegister();
        register.addRoute("/", new MockCompileContext<>("/", "p1", null, Page.class));
        Map.Entry<RouteInfoKey, CompileContext> info = register.iterator().next();
        assertEquals("/", info.getKey().getUrlMatching());
        register = getRegister();
        register.addRoute("/:id", new MockCompileContext<>("/:id", "p1", null, Page.class));
        info = register.iterator().next();
        assertEquals("/*", info.getKey().getUrlMatching());
    }

    @Test
    void testAddRouteConflict() {
        RouteRegister register = new N2oRouteRegister();
        register.addRoute("/a/:1", new MockCompileContext<>("/a/:1", "1", null, Page.class));
        try {
            register.addRoute("/a/:1", new MockCompileContext<>("/a/:1", "2", null, Page.class));
            fail();
        } catch (RouteAlreadyExistsException e) {
            assertThat(e.getMessage(), is("Маршрут '/a/:1' для класса 'Page' уже существует"));
        }
    }

    @Test
    void testClear() {
        RouteRegister register = getRegister();
        register.addRoute("/p/w", new MockCompileContext<>("/p/w", "pW", null, Page.class));
        register.addRoute("/p/w/c/b", new MockCompileContext<>("/p/w/c/b", "pWcB", null, Page.class));
        register.addRoute("/p/w/c", new MockCompileContext<>("/p/w/c", "pWc", null, Page.class));
        register.clearAll();
        assertFalse(register.iterator().hasNext());
    }

    @Test
    void testRouteRepository() {
        TestRouteRepository repository = new TestRouteRepository();
        RouteRegister register = new N2oRouteRegister(repository);

        MockCompileContext<Page, Object> context = new MockCompileContext<>("/p/w", "pW", null, Page.class);
        RouteInfoKey key = new RouteInfoKey("/p/w", context.getCompiledClass());
        repository.save(key, context);

        context = new MockCompileContext<>("/p/w/c/b", "pWcB", null, Page.class);
        key = new RouteInfoKey("/p/w/c/b", context.getCompiledClass());
        repository.save(key, context);

        assertFalse(register.iterator().hasNext());
        assertEquals(2, repository.getAll().size());

        register.addRoute("/p/w/c", new MockCompileContext<>("/p/w/c", "pWc", null, Page.class));
        String[] sortedUrl = new String[]{"/p/w/c/b", "/p/w/c", "/p/w"};
        Iterator<Map.Entry<RouteInfoKey, CompileContext>> iter = register.iterator();
        for (int i = 0; iter.hasNext(); i++) {
            Map.Entry<RouteInfoKey, CompileContext> info = iter.next();
            assertEquals(sortedUrl[i], info.getKey().getUrlMatching());
        }

        assertEquals(3, repository.getAll().size());
    }

    private RouteRegister getRegister() {
        return new N2oRouteRegister(new TestRouteRepository());
    }

    private static class TestRouteRepository implements ConfigRepository<RouteInfoKey, CompileContext> {

        Map<RouteInfoKey, CompileContext> repository = new HashMap<>();

        @Override
        public CompileContext save(RouteInfoKey key, CompileContext value) {
            return repository.put(key, value);
        }

        @Override
        public Map<RouteInfoKey, CompileContext> getAll() {
            return repository;
        }

        @Override
        public void clearAll() {
            repository.clear();
        }
    }
}
