package net.n2oapp.framework.access.metadata.merge;

import net.n2oapp.framework.access.metadata.accesspoint.AccessPoint;
import net.n2oapp.framework.access.metadata.schema.permission.N2oPermission;
import net.n2oapp.framework.access.metadata.schema.role.N2oRole;
import net.n2oapp.framework.access.metadata.schema.simple.N2oSimpleAccessSchema;
import net.n2oapp.framework.access.metadata.schema.user.N2oUserAccess;
import net.n2oapp.framework.api.metadata.Source;
import net.n2oapp.framework.config.metadata.compile.BaseSourceMerger;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.Objects.nonNull;

/**
 * Объединение правил исходных схем доступа в порядке добавления.
 */
@Component
public class N2oSimpleAccessSchemaMerger implements BaseSourceMerger<N2oSimpleAccessSchema> {
    @Override
    public Class<? extends Source> getSourceClass() {
        return N2oSimpleAccessSchema.class;
    }

    @Override
    public N2oSimpleAccessSchema merge(N2oSimpleAccessSchema ref, N2oSimpleAccessSchema source) {
        source.setN2oPermissions(mergeById(source.getN2oPermissions(), ref.getN2oPermissions(),
                N2oPermission::getId, this::copyPermission,
                N2oPermission::getAccessPoints, N2oPermission::setAccessPoints, N2oPermission[]::new));
        source.setN2oRoles(mergeById(source.getN2oRoles(), ref.getN2oRoles(),
                N2oRole::getId, this::copyRole,
                N2oRole::getAccessPoints, N2oRole::setAccessPoints, N2oRole[]::new));
        source.setN2oUserAccesses(mergeById(source.getN2oUserAccesses(), ref.getN2oUserAccesses(),
                N2oUserAccess::getId, this::copyUser,
                N2oUserAccess::getAccessPoints, N2oUserAccess::setAccessPoints, N2oUserAccess[]::new));
        source.setAuthenticatedPoints(mergePoints(source.getAuthenticatedPoints(), ref.getAuthenticatedPoints()));
        source.setAnonymousPoints(mergePoints(source.getAnonymousPoints(), ref.getAnonymousPoints()));
        source.setPermitAllPoints(mergePoints(source.getPermitAllPoints(), ref.getPermitAllPoints()));
        return source;
    }

    /**
     * Сливает элементы всех схем по ID. Точки доступа объединяются в один массив.
     */
    private <T> T[] mergeById(T[] source, T[] ref,
                             Function<T, String> getId,
                             UnaryOperator<T> copyItem,
                             Function<T, AccessPoint[]> getAccessPoints,
                             BiConsumer<T, AccessPoint[]> setAccessPoints,
                             IntFunction<T[]> arrayFactory) {
        Map<String, List<T>> grouped = Stream.of(source, ref)
                .filter(Objects::nonNull)
                .flatMap(Arrays::stream)
                .filter(Objects::nonNull)
                .filter(item -> nonNull(getId.apply(item)))
                .collect(Collectors.groupingBy(getId, LinkedHashMap::new, Collectors.toList()));

        List<T> result = new ArrayList<>(grouped.size());
        grouped.values().forEach(items -> {
            T copy = copyItem.apply(items.getFirst());
            List<AccessPoint> buffer = new ArrayList<>();
            for (T item : items) {
                AccessPoint[] points = getAccessPoints.apply(item);
                if (nonNull(points) && points.length > 0) Collections.addAll(buffer, points);
            }
            setAccessPoints.accept(copy, buffer.toArray(new AccessPoint[0]));
            result.add(copy);
        });
        return result.toArray(arrayFactory);
    }

    private AccessPoint[] mergePoints(AccessPoint[] source, AccessPoint[] ref) {
        return Stream.of(source, ref)
                .filter(Objects::nonNull)
                .flatMap(Arrays::stream)
                .toArray(AccessPoint[]::new);
    }

    private N2oPermission copyPermission(N2oPermission original) {
        N2oPermission copy = new N2oPermission();
        copy.setId(original.getId());
        copy.setName(original.getName());
        return copy;
    }

    private N2oRole copyRole(N2oRole original) {
        N2oRole copy = new N2oRole();
        copy.setId(original.getId());
        copy.setName(original.getName());
        return copy;
    }

    private N2oUserAccess copyUser(N2oUserAccess original) {
        N2oUserAccess copy = new N2oUserAccess();
        copy.setId(original.getId());
        return copy;
    }
}
