package net.n2oapp.framework.sandbox.scanner;

import net.n2oapp.framework.api.register.SourceTypeRegister;
import net.n2oapp.framework.config.register.scanner.OverrideInfoScanner;
import net.n2oapp.framework.sandbox.file_storage.FileStorage;
import net.n2oapp.framework.sandbox.file_storage.model.FileModel;
import net.n2oapp.framework.sandbox.file_storage.model.ProjectFileName;
import net.n2oapp.framework.sandbox.templates.ProjectTemplateHolder;
import net.n2oapp.framework.sandbox.templates.TemplateModel;

import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static net.n2oapp.framework.sandbox.utils.FileUtil.findResources;

public class ProjectFileScanner implements OverrideInfoScanner<ProjectFileInfo> {

    private final Supplier<List<ProjectFileInfo>> scanProject;

    public ProjectFileScanner(String projectId, SourceTypeRegister typeRegister, FileStorage fileStorage,
                              ProjectTemplateHolder templatesHolder) {
        this(() -> {
            TemplateModel templateModel = templatesHolder.getTemplateModel(projectId);
            List<FileModel> files = templateModel == null
                    ? fileStorage.getProjectFiles(projectId)
                    : findResources(templateModel.getTemplateId());
            return ProjectFileScanUtil.scanLoadedFiles(typeRegister, files);
        });
    }

    public ProjectFileScanner(SourceTypeRegister typeRegister, List<FileModel> files) {
        this(() -> ProjectFileScanUtil.scanLoadedFiles(typeRegister, files));
    }

    public ProjectFileScanner(String projectId, SourceTypeRegister typeRegister, List<ProjectFileName> fileNames) {
        this(() -> scanStoredFiles(projectId, typeRegister, fileNames));
    }

    private static List<ProjectFileInfo> scanStoredFiles(String projectId, SourceTypeRegister typeRegister,
                                                         List<ProjectFileName> fileNames) {
        Set<String> paths = fileNames.stream().map(ProjectFileName::relativePath).collect(Collectors.toSet());
        return ProjectFileScanUtil.scan(typeRegister, fileNames, ProjectFileName::name, (file, id, sourceClass) -> {
            // При одинаковых именах S3 исторически читал файл из корня проекта.
            String name = file.name();
            String fileName = paths.contains(name) ? name : file.relativePath();
            return new ProjectFileInfo(id, sourceClass, projectId, fileName);
        });
    }

    private ProjectFileScanner(Supplier<List<ProjectFileInfo>> scanProject) {
        this.scanProject = scanProject;
    }

    @Override
    public List<ProjectFileInfo> scan() {
        return scanProject.get();
    }
}
