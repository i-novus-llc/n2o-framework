package net.n2oapp.framework.sandbox.file_storage;

import net.n2oapp.framework.sandbox.file_storage.model.FileModel;
import net.n2oapp.framework.sandbox.file_storage.model.ProjectFileName;

import java.util.List;

public interface FileStorage {

    /**
     * Сохранение файла
     *
     * @param projectId Идентификатор проекта
     * @param file      Имя файла
     * @param source    Содержимое файла
     */
    void saveFile(String projectId, String file, String source);

    /**
     * Получение содержимого файла
     *
     * @param projectId Идентификатор проекта
     * @param file      Имя файла
     * @return Содержимое файла
     */
    String getFileContent(String projectId, String file);

    /**
     * Получение списка файлов
     *
     * @param projectId Идентификатор проекта
     * @return Список моделей файлов
     */
    List<FileModel> getProjectFiles(String projectId);

    /**
     * Получение имён и путей файлов проекта относительно его каталога.
     * Штатные хранилища перечисляют имена без чтения содержимого.
     *
     * @param projectId Идентификатор проекта
     * @return Список файлов с путями для передачи в {@link #getFileContent(String, String)}
     */
    default List<ProjectFileName> getProjectFileNames(String projectId) {
        return getProjectFiles(projectId).stream().map(FileModel::getFile).map(ProjectFileName::new).toList();
    }

    /**
     * Проверка существования проекта
     *
     * @param projectId Идентификатор проекта
     * @return true - проект существует, false - проект не существует
     */
    boolean isProjectExists(String projectId);
}
