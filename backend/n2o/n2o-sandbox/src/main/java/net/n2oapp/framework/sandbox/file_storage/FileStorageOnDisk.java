package net.n2oapp.framework.sandbox.file_storage;

import net.n2oapp.framework.config.register.storage.Node;
import net.n2oapp.framework.config.register.storage.PathUtil;
import net.n2oapp.framework.config.util.FileSystemUtil;
import net.n2oapp.framework.sandbox.file_storage.model.FileModel;
import net.n2oapp.framework.sandbox.file_storage.model.ProjectFileName;
import org.springframework.beans.factory.annotation.Value;

import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import static net.n2oapp.framework.config.register.storage.PathUtil.convertRootPathToUrl;

public class FileStorageOnDisk implements FileStorage {

    @Value("${n2o.config.path}")
    private String basePath;

    @Override
    public void saveFile(String projectId, String file, String source) {
        String fileFolder = getProjectPath(projectId) + "/" + file;
        FileSystemUtil.saveContentToFile(source, new File(fileFolder));
    }

    @Override
    public String getFileContent(String projectId, String file) {
        String uri = convertRootPathToUrl(getProjectPath(projectId) + "/" + file);
        return FileSystemUtil.getContentByUri(uri, false);
    }

    @Override
    public List<FileModel> getProjectFiles(String projectId) {
        List<FileModel> files = new ArrayList<>();
        for (Node node : findProjectNodes(projectId)) {
            files.add(new FileModel().setFile(node.getLocalPath()).setSource(node.retrieveContent()));
        }
        return files;
    }

    @Override
    public List<ProjectFileName> getProjectFileNames(String projectId) {
        return findProjectNodes(projectId).stream().map(Node::getLocalPath).map(ProjectFileName::new).toList();
    }

    @Override
    public boolean isProjectExists(String projectId) {
        return Paths.get(getProjectPath(projectId) + "/index.page.xml").toFile().exists();
    }

    private List<Node> findProjectNodes(String projectId) {
        String uri = convertRootPathToUrl(getProjectPath(projectId));
        String pattern = PathUtil.convertUrlToPattern(uri, "*", "*");
        List<Node> nodes = new ArrayList<>();
        for (Node node : FileSystemUtil.getNodesByLocationPattern(pattern)) {
            if (node.getLocalPath().endsWith("index.page.xml"))
                nodes.addFirst(node);
            else
                nodes.add(node);
        }
        return nodes;
    }

    private String getProjectPath(String projectId) {
        return basePath + "/" + projectId;
    }
}

