package net.n2oapp.framework.sandbox.templates;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.core.io.support.ResourcePatternUtils;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Компонент поиска совпадений в проектах по входной строке
 */
@Component
@Slf4j
public class ProjectSearcher {

    private static final int PROJECT_LIMIT = 30;
    private static final int PROJECT_MATCHES_LIMIT = 10;

    @Value("${n2o.sandbox.project-search-folders:/examples,/data,/access,/routing,/cases,/uxcomponents,/uxcases}")
    private List<String> projectFolders;

    @Autowired
    private ResourceLoader resourceLoader;


    public List<SearchProjectModel> search(String text, String fileType) throws IOException {
        String suffix = StringUtils.isEmpty(fileType) ? "" : "." + fileType;
        Map<String, SearchProjectModel> projectsMap = new LinkedHashMap<>();

        for (String folder : projectFolders) {
            Resource[] resources = ResourcePatternUtils
                    .getResourcePatternResolver(resourceLoader)
                    .getResources("classpath*:" + folder + "/**");

            for (Resource resource : resources) {
                if (processResource(resource, folder, text, suffix, projectsMap))
                    break;
            }
        }
        return new ArrayList<>(projectsMap.values());
    }

    /**
     * Обрабатывает один ресурс. Возвращает {@code true}, если внешний цикл
     * нужно прервать (достигнут лимит PROJECT_LIMIT), иначе {@code false}.
     */
    private boolean processResource(Resource resource, String folder, String text, String suffix,
                                    Map<String, SearchProjectModel> projectsMap) throws IOException {
        if (!isSearchable(resource, suffix))
            return false;

        String projectId = getProjectId(resource.getURL().toString(), folder);
        if (!projectsMap.containsKey(projectId) && projectsMap.size() == PROJECT_LIMIT)
            return true;
        if (projectsMap.containsKey(projectId)
                && projectsMap.get(projectId).getItems().size() == PROJECT_MATCHES_LIMIT)
            return false;

        try (Stream<String> lines = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8)).lines()) {
            List<String> linesList = lines.toList();
            for (int i = 0; i < linesList.size(); i++) {
                if (StringUtils.containsIgnoreCase(linesList.get(i), text)) {
                    projectsMap.computeIfAbsent(projectId,
                            id -> new SearchProjectModel(id, new ArrayList<>()));
                    projectsMap.get(projectId).getItems().add(
                            new SearchProjectModel.Item(
                                    getFileName(resource),
                                    linesList.get(i).trim(),
                                    i + 1));
                    if (projectsMap.get(projectId).getItems().size() == PROJECT_MATCHES_LIMIT)
                        break;
                }
            }
        } catch (Exception e) {
            log.error("Error while reading file: {}/{}", folder, getFileName(resource), e);
        }
        return false;
    }

    private boolean isSearchable(Resource resource, String suffix) {
        if (!resource.isReadable())
            return false;
        String filename = resource.getFilename();
        return filename != null && !filename.equals("_ai.json") && filename.endsWith(suffix);
    }

    private String getProjectId(String file, String folder) {
        return file.substring(file.indexOf(folder) + 1, file.lastIndexOf("/")).replace("/", "_");
    }

    private String getFileName(Resource resource) throws IOException {
        return resource.getURL().toString().substring(resource.getURL().toString().lastIndexOf("/") + 1);
    }
}
