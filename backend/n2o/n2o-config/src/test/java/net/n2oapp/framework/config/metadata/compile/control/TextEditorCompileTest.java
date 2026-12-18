package net.n2oapp.framework.config.metadata.compile.control;

import net.n2oapp.framework.api.metadata.control.plain.N2oTextEditor;
import net.n2oapp.framework.config.metadata.compile.N2oCompileProcessor;
import net.n2oapp.framework.config.metadata.compile.context.PageContext;
import net.n2oapp.framework.config.test.N2oTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class TextEditorCompileTest extends N2oTestBase {
    private static final String DEFAULT_TOOLBAR = "META-INF/resources/texteditor/toolbar/toolbar.json";
    private static final String CUSTOM_TOOLBAR = "net/n2oapp/framework/config/mapping/toolbar.json";
    private final TextEditorCompiler compiler = new TextEditorCompiler();

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
    }

    @Test
    void readsEachClasspathToolbarOnce() {
        Thread thread = Thread.currentThread();
        ClassLoader original = thread.getContextClassLoader();
        var loader = new ClassLoader(original) {
            int reads;

            @Override
            public InputStream getResourceAsStream(String name) {
                if (DEFAULT_TOOLBAR.equals(name) || CUSTOM_TOOLBAR.equals(name))
                    reads++;
                return super.getResourceAsStream(name);
            }
        };
        thread.setContextClassLoader(loader);
        try {
            Map<?, ?> defaults = compileToolbar(null);
            Map<?, ?> custom = compileToolbar(CUSTOM_TOOLBAR);
            assertEquals(true, ((Map<?, ?>) custom.get("inline")).get("visible"));
            assertEquals(defaults, compileToolbar("classpath:" + DEFAULT_TOOLBAR));
            assertEquals(custom, compileToolbar("classpath:" + CUSTOM_TOOLBAR));
            assertEquals(2, loader.reads);
        } finally {
            thread.setContextClassLoader(original);
        }
    }

    @Test
    void isolatesToolbarSettingsBetweenFields() {
        Map<?, ?> inline = (Map<?, ?>) compileToolbar(null).get("inline");
        List<?> options = (List<?>) inline.get("options");
        assertFalse(options.isEmpty());
        List<?> original = List.copyOf(options);
        options.clear();

        Map<?, ?> next = (Map<?, ?>) compileToolbar(null).get("inline");
        assertEquals(original, next.get("options"));
    }

    @Test
    void reloadsExternalToolbar(@TempDir Path directory) throws IOException {
        Path file = directory.resolve("toolbar.json");
        Files.writeString(file, "{\"options\":[\"inline\"]}");
        assertEquals(List.of("inline"), compileToolbar(file.toUri().toString()).get("options"));
        Files.writeString(file, "{\"options\":[\"list\"]}");
        assertEquals(List.of("list"), compileToolbar(file.toUri().toString()).get("options"));
    }

    private Map<?, ?> compileToolbar(String url) {
        N2oTextEditor source = new N2oTextEditor();
        source.setId("editor");
        source.setToolbarUrl(url);
        N2oCompileProcessor processor = new N2oCompileProcessor(builder.getEnvironment());
        return (Map<?, ?>) compiler.compile(source, new PageContext("test"), processor).getControl().getToolbarConfig();
    }
}
