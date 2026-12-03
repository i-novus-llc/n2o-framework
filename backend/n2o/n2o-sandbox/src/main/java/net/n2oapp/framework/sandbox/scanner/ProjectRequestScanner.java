package net.n2oapp.framework.sandbox.scanner;

import net.n2oapp.framework.api.register.SourceTypeRegister;
import net.n2oapp.framework.config.register.scanner.OverrideInfoScanner;
import net.n2oapp.framework.sandbox.file_storage.model.FileModel;

import java.util.List;

/**
 * Сканер для считывания проекта пришедшего в запросе
 */
public class ProjectRequestScanner implements OverrideInfoScanner<ProjectFileInfo> {

    private final SourceTypeRegister typeRegister;
    private final List<FileModel> files;

    public ProjectRequestScanner(SourceTypeRegister typeRegister, List<FileModel> files) {
        this.typeRegister = typeRegister;
        this.files = files;
    }

    @Override
    public List<ProjectFileInfo> scan() {
        return ProjectFileScanUtil.scanLoadedFiles(typeRegister, files);
    }
}
