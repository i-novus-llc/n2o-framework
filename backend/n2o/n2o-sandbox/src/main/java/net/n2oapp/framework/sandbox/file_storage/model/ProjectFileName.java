package net.n2oapp.framework.sandbox.file_storage.model;

/**
 * Имя для поиска метаданных и относительный путь для чтения файла.
 */
public record ProjectFileName(String name, String relativePath) {

    public ProjectFileName(String name) {
        this(name, name);
    }
}
