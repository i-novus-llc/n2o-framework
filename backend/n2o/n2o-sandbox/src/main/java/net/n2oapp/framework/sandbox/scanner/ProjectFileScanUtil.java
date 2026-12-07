package net.n2oapp.framework.sandbox.scanner;

import net.n2oapp.framework.api.metadata.SourceMetadata;
import net.n2oapp.framework.api.register.SourceTypeRegister;
import net.n2oapp.framework.sandbox.file_storage.model.FileModel;
import net.n2oapp.framework.sandbox.utils.FileNameUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

final class ProjectFileScanUtil {

    private ProjectFileScanUtil() {
    }

    static List<ProjectFileInfo> scanLoadedFiles(SourceTypeRegister typeRegister, List<FileModel> files) {
        return scan(typeRegister, files, FileModel::getFile, (file, id, sourceClass) -> {
            ProjectFileInfo info = new ProjectFileInfo(id, sourceClass);
            info.setSource(file.getSource());
            return info;
        });
    }

    static <F> List<ProjectFileInfo> scan(SourceTypeRegister typeRegister, List<F> files,
                                          Function<F, String> getFileName, FileInfoFactory<F> factory) {
        List<ProjectFileInfo> result = new ArrayList<>();
        for (F file : files) {
            String name = getFileName.apply(file);
            if (FileNameUtil.isSourceFile(name)) {
                Class<? extends SourceMetadata> sourceClass =
                        typeRegister.get(FileNameUtil.getTypeFromFile(name)).getBaseSourceClass();
                result.add(factory.create(file, FileNameUtil.getNameFromFile(name), sourceClass));
            }
        }
        return result;
    }

    @FunctionalInterface
    interface FileInfoFactory<F> {
        ProjectFileInfo create(F file, String id, Class<? extends SourceMetadata> sourceClass);
    }
}
