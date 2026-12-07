package net.n2oapp.framework.sandbox.file_storage;

import net.n2oapp.framework.sandbox.file_storage.model.FileModel;
import net.n2oapp.framework.sandbox.file_storage.model.ProjectFileName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FileStorageOnDiskTest {

    @TempDir
    Path directory;

    @Test
    void listsRelativeNamesInProjectOrderAndReadsTheirContent() throws IOException {
        Path project = Files.createDirectory(directory.resolve("project"));
        Path folder = Files.createDirectory(project.resolve("nested folder"));
        Files.writeString(project.resolve("index.page.xml"), "Главная");
        Files.writeString(folder.resolve("example.query.xml"), "Запрос");
        Files.writeString(project.resolve("data.json"), "[]");

        FileStorageOnDisk storage = new FileStorageOnDisk();
        ReflectionTestUtils.setField(storage, "basePath", directory.toString());

        List<ProjectFileName> names = storage.getProjectFileNames("project");

        assertEquals(3, names.size());
        assertEquals(new ProjectFileName("index.page.xml"), names.getFirst());
        List<FileModel> files = storage.getProjectFiles("project");
        assertEquals(names, files.stream().map(FileModel::getFile).map(ProjectFileName::new).toList());
        for (FileModel file : files) {
            assertEquals(file.getSource(), storage.getFileContent("project", file.getFile()));
        }
    }
}
