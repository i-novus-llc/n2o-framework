package net.n2oapp.framework.sandbox.engine.thread_local;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.n2oapp.framework.sandbox.file_storage.model.ProjectFileName;

import java.util.List;
import java.util.Objects;

/**
 * Хранение идентификатора проекта и списка его файлов в потоке запроса
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ThreadLocalProjectId {

    private static final ThreadLocal<ProjectContext> threadLocal = new ThreadLocal<>();

    public static String getProjectId() {
        ProjectContext project = threadLocal.get();
        return project == null ? null : project.id();
    }

    public static void setProjectId(String projectId) {
        setProjectId(projectId, null);
    }

    public static void setProjectId(String projectId, List<ProjectFileName> fileNames) {
        threadLocal.set(new ProjectContext(projectId, fileNames));
    }

    public static boolean mayHaveFile(String projectId, String relativePath) {
        ProjectContext project = threadLocal.get();
        if (project == null || project.fileNames() == null || !Objects.equals(project.id(), projectId)) {
            return true;
        }
        return project.fileNames().stream().anyMatch(file -> file.relativePath().equals(relativePath));
    }

    public static void clear() {
        threadLocal.remove();
    }

    private record ProjectContext(String id, List<ProjectFileName> fileNames) {
    }
}
