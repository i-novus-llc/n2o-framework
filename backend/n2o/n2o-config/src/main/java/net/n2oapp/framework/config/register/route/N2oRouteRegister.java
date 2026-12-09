package net.n2oapp.framework.config.register.route;

import net.n2oapp.framework.api.event.MetadataChangedEvent;
import net.n2oapp.framework.api.event.N2oEventListener;
import net.n2oapp.framework.api.metadata.Compiled;
import net.n2oapp.framework.api.metadata.compile.CompileContext;
import net.n2oapp.framework.api.register.route.RouteInfoKey;
import net.n2oapp.framework.api.register.route.RouteRegister;
import net.n2oapp.framework.config.register.ConfigRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Iterator;
import java.util.Map;
import java.util.SortedMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Хранилище RouteInfo
 */
public class N2oRouteRegister implements RouteRegister, N2oEventListener<MetadataChangedEvent> {
    private static final Logger logger = LoggerFactory.getLogger(N2oRouteRegister.class);

    private final SortedMap<RouteInfoKey, CompileContext> register = new ConcurrentSkipListMap<>();
    private final ConfigRepository<RouteInfoKey, CompileContext> repository;

    public N2oRouteRegister() {
        this.repository = new StubRouteRepository();
    }

    public N2oRouteRegister(ConfigRepository<RouteInfoKey, CompileContext> repository) {
        this.repository = repository;
    }

    @Override
    public void addRoute(String urlPattern, CompileContext<? extends Compiled, ?> context) {
        if (register.isEmpty()) synchronize();

        RouteInfoKey key = new RouteInfoKey(urlPattern, context.getCompiledClass());
        if (!key.getUrlMatching().startsWith("/"))
            throw new IncorrectRouteException(key.getUrlMatching());

        CompileContext registeredContext = register.get(key);
        if (registeredContext != null &&
                repository instanceof StubRouteRepository &&
                !context.equals(registeredContext)) {
            throw new RouteAlreadyExistsException(urlPattern, context.getCompiledClass());
        } else if (registeredContext == null || !context.isIdentical(registeredContext)) {
            register.put(key, context);
            repository.save(key, context);
            logger.info("Register route: '{}' to [{}]", context, urlPattern);
        }
    }

    @Override
    public Iterator<Map.Entry<RouteInfoKey, CompileContext>> iterator() {
        return register.entrySet().iterator();
    }

    @Override
    public <D extends Compiled, C extends CompileContext<D, ?>> C get(String urlPattern, Class<D> compiledClass,
                                                                      Class<C> contextClass) {
        RouteInfoKey key = new RouteInfoKey(urlPattern, compiledClass);
        return contextClass.cast(register.get(key));
    }

    @Override
    public void clearAll() {
        register.clear();
        repository.clearAll();
    }

    @Override
    public boolean synchronize() {
        Map<RouteInfoKey, CompileContext> stored = repository.getAll();
        for (Map.Entry<RouteInfoKey, CompileContext> entry : register.entrySet()) {
            if (!stored.containsKey(entry.getKey())) repository.save(entry.getKey(), entry.getValue());
        }

        boolean result = false;
        for (Map.Entry<RouteInfoKey, CompileContext> entry : stored.entrySet()) {
            register.put(entry.getKey(), entry.getValue());
            if (!register.containsKey(entry.getKey())) {
                result = true;
                logger.info("Register route from repository: '{}' to [{}]", entry.getValue(), entry.getKey().getUrlMatching());
            }
        }
        return result;
    }

    @Override
    public void handleEvent(MetadataChangedEvent event) {
        this.clearAll();
    }
}
