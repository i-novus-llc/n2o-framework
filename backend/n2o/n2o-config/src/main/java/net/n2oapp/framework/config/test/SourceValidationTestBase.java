package net.n2oapp.framework.config.test;

import net.n2oapp.framework.api.metadata.validation.exception.N2oMetadataValidationException;
import net.n2oapp.framework.config.selective.CompileInfo;

import java.util.Objects;

/**
 * Базовый класс для тестирования валидаций
 */
public abstract class SourceValidationTestBase extends N2oTestBase {

    protected void validate(String pathXml) {
        CompileInfo info = new CompileInfo(pathXml);
        builder.sources(info).read().validate().get(info.getId(), info.getBaseSourceClass());
    }

    protected void assertValidationError(String pathXml, String expectedMessage) {
        String format = "%s%nExpected: %s%nActual:   %s";
        try {
            validate(pathXml);
        } catch (N2oMetadataValidationException e) {
            if (!Objects.equals(expectedMessage, e.getMessage()))
                throw new AssertionError(format.formatted(pathXml, expectedMessage, e.getMessage()), e);
            return;
        }
        throw new AssertionError("Для %s ожидалась ошибка валидации <%s>".formatted(pathXml, expectedMessage));
    }
}
