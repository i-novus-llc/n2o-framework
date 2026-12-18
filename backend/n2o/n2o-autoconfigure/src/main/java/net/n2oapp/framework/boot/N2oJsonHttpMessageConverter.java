package net.n2oapp.framework.boot;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import org.jspecify.annotations.Nullable;
import org.springframework.http.converter.json.AbstractJsonHttpMessageConverter;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;

/**
 * Использует маппер и сериализаторы Jackson 2 из N2O для REST-запросов.
 */
final class N2oJsonHttpMessageConverter extends AbstractJsonHttpMessageConverter {
    private final ObjectMapper mapper;

    N2oJsonHttpMessageConverter(ObjectMapper mapper) {
        this.mapper = mapper;
        // Сохраняем Content-Type application/json без параметра charset.
        setDefaultCharset(null);
    }

    @Override
    protected Object readInternal(Type type, Reader reader) throws IOException {
        return mapper.readerFor(mapper.constructType(type))
                .without(JsonParser.Feature.AUTO_CLOSE_SOURCE)
                .readValue(reader);
    }

    @Override
    protected void writeInternal(Object object, @Nullable Type type, Writer writer) throws IOException {
        ObjectWriter objectWriter = mapper.writer();
        if (type != null) {
            JavaType javaType = mapper.constructType(type);
            if (javaType.isContainerType())
                objectWriter = objectWriter.forType(javaType);
        }
        objectWriter.writeValue(writer, object);
    }

    @Override
    protected boolean supportsRepeatableWrites(Object object) {
        return true;
    }
}
