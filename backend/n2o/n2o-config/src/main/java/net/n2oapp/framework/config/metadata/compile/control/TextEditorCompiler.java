package net.n2oapp.framework.config.metadata.compile.control;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import net.n2oapp.framework.api.exception.N2oException;
import net.n2oapp.framework.api.metadata.Source;
import net.n2oapp.framework.api.metadata.compile.CompileContext;
import net.n2oapp.framework.api.metadata.compile.CompileProcessor;
import net.n2oapp.framework.api.metadata.compile.building.Placeholders;
import net.n2oapp.framework.api.metadata.control.plain.N2oTextEditor;
import net.n2oapp.framework.api.metadata.meta.control.StandardField;
import net.n2oapp.framework.api.metadata.meta.control.TextEditor;
import net.n2oapp.framework.config.register.storage.PathUtil;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static net.n2oapp.framework.api.metadata.local.util.CompileUtil.castDefault;


/**
 * Компиляция компонента редактирования текста
 */
@Component
public class TextEditorCompiler extends StandardFieldCompiler<TextEditor, N2oTextEditor> {
    private static final ObjectReader TOOLBAR_READER = new ObjectMapper().readerFor(LinkedHashMap.class);
    private final ResourceLoader resourceLoader = new DefaultResourceLoader();
    private final Map<ClassPathResource, LinkedHashMap<String, Object>> toolbarCache = new ConcurrentHashMap<>();

    @Override
    protected String getControlSrcProperty() {
        return "n2o.api.control.text_editor.src";
    }

    @Override
    public Class<? extends Source> getSourceClass() {
        return N2oTextEditor.class;
    }

    @Override
    public StandardField<TextEditor> compile(N2oTextEditor source, CompileContext<?, ?> context, CompileProcessor p) {
        TextEditor textEditor = new TextEditor();
        textEditor.setName(p.resolveJS(source.getLabel()));
        compileToolbar(source, textEditor, p);
        return compileStandardField(textEditor, source, context, p);
    }

    private void compileToolbar(N2oTextEditor source, TextEditor compiled, CompileProcessor p) {
        String toolbarUrl = castDefault(source.getToolbarUrl(),
                () -> p.resolve(Placeholders.property("n2o.api.control.text_editor.toolbar_url"), String.class));
        if (toolbarUrl == null) return;
        Resource resource = resourceLoader.getResource(PathUtil.convertPathToClasspathUri(toolbarUrl));
        if (resource instanceof ClassPathResource classPathResource) {
            var config = toolbarCache.computeIfAbsent(classPathResource, this::readToolbar);
            compiled.setToolbarConfig(copyToolbarValue(config));
        } else {
            compiled.setToolbarConfig(readToolbar(resource));
        }
    }

    private LinkedHashMap<String, Object> readToolbar(Resource resource) {
        try (InputStream is = resource.getInputStream()) {
            return TOOLBAR_READER.readValue(is);
        } catch (IOException e) {
            throw new N2oException(e);
        }
    }

    // У каждого поля должны быть свои изменяемые коллекции, включая вложенные настройки.
    private Serializable copyToolbarValue(Object value) {
        if (value instanceof Map<?, ?> map) {
            var copy = LinkedHashMap.newLinkedHashMap(map.size());
            map.forEach((key, item) -> copy.put(key, copyToolbarValue(item)));
            return copy;
        }
        if (value instanceof List<?> list) {
            var copy = new ArrayList<>(list.size());
            list.forEach(item -> copy.add(copyToolbarValue(item)));
            return copy;
        }
        return (Serializable) value;
    }
}
