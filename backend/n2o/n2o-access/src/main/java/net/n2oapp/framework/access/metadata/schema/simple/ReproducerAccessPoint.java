package net.n2oapp.framework.access.metadata.schema.simple;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.n2oapp.framework.access.metadata.accesspoint.AccessPoint;
import net.n2oapp.framework.access.metadata.accesspoint.model.N2oObjectAccessPoint;
import net.n2oapp.framework.access.metadata.accesspoint.model.N2oPageAccessPoint;

import java.util.List;
import java.util.function.BiConsumer;

import static java.util.Arrays.stream;
import static net.n2oapp.framework.api.metadata.local.util.CompileUtil.copy;

/**
 * Делает из одной точки доступа, с заданным через запятую параметром, несколько с одним
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ReproducerAccessPoint {

    public static void reproduceAccessPoint(AccessPoint accessPoint, final List<AccessPoint> pointList) {
        if (accessPoint instanceof N2oObjectAccessPoint ap)
            split(ap, ap.getAction(), N2oObjectAccessPoint::setAction, pointList);
        else if (accessPoint instanceof N2oPageAccessPoint pageAccessPoint)
            split(pageAccessPoint, pageAccessPoint.getPage(), N2oPageAccessPoint::setPage, pointList);
    }

    private static <T extends AccessPoint> void split(T accessPoint, String val, BiConsumer<T, String> setter,
                                                      final List<AccessPoint> pointList) {
        if (val != null && val.contains(",")) {
            String[] split = val.replaceAll("\\s+", "").split(",");
            List<T> list = stream(split)
                    .map(str -> {
                        T point = copy(accessPoint);
                        setter.accept(point, str);
                        return point;
                    }).toList();
            pointList.remove(accessPoint);
            pointList.addAll(list);
        }
    }
}
