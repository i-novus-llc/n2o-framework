package net.n2oapp.framework.sandbox.loader;

import net.n2oapp.framework.api.exception.N2oException;
import net.n2oapp.framework.api.metadata.SourceMetadata;
import net.n2oapp.framework.api.metadata.reader.NamespaceReaderFactory;
import net.n2oapp.framework.api.reader.SourceLoader;
import net.n2oapp.framework.config.io.MetadataParamHolder;
import net.n2oapp.framework.config.reader.MetadataReaderException;
import net.n2oapp.framework.config.register.route.RouteUtil;
import net.n2oapp.framework.sandbox.file_storage.FileStorage;
import net.n2oapp.framework.sandbox.scanner.ProjectFileInfo;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.JDOMException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static net.n2oapp.framework.config.selective.SelectiveUtil.getSAXBuilder;

public class ProjectFileLoader implements SourceLoader<ProjectFileInfo> {

    private final NamespaceReaderFactory elementReaderFactory;
    private final FileStorage fileStorage;

    public ProjectFileLoader(NamespaceReaderFactory elementReaderFactory) {
        this(elementReaderFactory, null);
    }

    public ProjectFileLoader(NamespaceReaderFactory elementReaderFactory, FileStorage fileStorage) {
        this.elementReaderFactory = elementReaderFactory;
        this.fileStorage = fileStorage;
    }

    @Override
    public <S extends SourceMetadata> S load(ProjectFileInfo info, String params) {
        Class<? extends SourceMetadata> sourceClass = info.getBaseSourceClass();
        try (InputStream inputStream = new ByteArrayInputStream(getSource(info).getBytes(StandardCharsets.UTF_8))) {
            MetadataParamHolder.setParams(RouteUtil.parseQueryParams(params));
            S source = read(info.getId(), inputStream);
            if (!sourceClass.isAssignableFrom(source.getClass()))
                throw new MetadataReaderException("read class [" + source.getClass() + "], but expected [" + sourceClass + "]");
            return source;
        } catch (Exception e) {
            throw N2oException.wrap(e);
        } finally {
            MetadataParamHolder.setParams(null);
        }
    }

    private String getSource(ProjectFileInfo info) {
        String source = info.getSource();
        if (source != null || info.getProjectId() == null) {
            return source;
        }
        source = fileStorage.getFileContent(info.getProjectId(), info.getFileName());
        if (source == null) {
            throw new N2oException("File %s not found".formatted(info.getFileName()));
        }
        info.setSource(source);
        return source;
    }

    @SuppressWarnings("unchecked")
    public <T extends SourceMetadata> T read(String id, InputStream xml) {
        Document doc;
        try {
            doc = getSAXBuilder().build(xml);
        } catch (JDOMException | IOException e) {
            throw new N2oException("Error reading metadata \"" + id + "\".\n" + e.getLocalizedMessage(), e);
        }
        Element root = doc.getRootElement();
        T n2o = (T) elementReaderFactory.produce(root).read(root);
        if (n2o == null)
            throw new MetadataReaderException("Xml Element Reader must return not null object");
        n2o.setId(id);
        return n2o;
    }
}
