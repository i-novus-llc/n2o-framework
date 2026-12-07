package net.n2oapp.framework.sandbox.file_storage;

import net.n2oapp.framework.sandbox.file_storage.model.FileModel;
import net.n2oapp.framework.sandbox.file_storage.model.ProjectFileName;
import org.apache.commons.io.IOUtils;
import software.amazon.awssdk.awscore.exception.AwsErrorDetails;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Класс хранения файлов в S3 хранилище
 */
public class S3FileStorage implements FileStorage {
    private final String bucketName;
    private final S3Client s3Client;

    public S3FileStorage(S3Client s3Client, String bucketName) {
        this.bucketName = bucketName;
        this.s3Client = s3Client;
        createBucketIfNotExists();
    }

    private static String getObjectId(String projectId, String file) {
        return projectId + "/" + file;
    }

    @Override
    public void saveFile(String projectId, String file, String source) {
        String objectKey = getObjectId(projectId, file);
        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(objectKey)
                        .build(),
                RequestBody.fromString(source)
        );
    }

    @Override
    public String getFileContent(String projectId, String file) {
        try (InputStream inputStream = s3Client.getObject(
                GetObjectRequest.builder()
                        .bucket(bucketName)
                        .key(getObjectId(projectId, file))
                        .build(),
                ResponseTransformer.toInputStream())) {
            return IOUtils.toString(inputStream, StandardCharsets.UTF_8);
        } catch (NoSuchKeyException e) {
            return null;
        } catch (S3Exception e) {
            if (isMissingObject(e)) {
                return null;
            }
            throw e;
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static boolean isMissingObject(S3Exception error) {
        if (error.statusCode() != 404 || error instanceof NoSuchBucketException) {
            return false;
        }
        String code = Optional.ofNullable(error.awsErrorDetails()).map(AwsErrorDetails::errorCode).orElse("");
        return switch (code) {
            case "", "404", "NotFound", "NoSuchKey" -> true;
            default -> false;
        };
    }

    @Override
    public List<ProjectFileName> getProjectFileNames(String projectId) {
        ListObjectsV2Request request = getProjectListRequest(projectId);
        return s3Client.listObjectsV2Paginator(request).contents().stream()
                .map(S3Object::key)
                .filter(key -> !key.endsWith("/"))
                .map(key -> key.substring(request.prefix().length()))
                .map(path -> new ProjectFileName(getBaseName(path), path))
                .toList();
    }

    @Override
    public List<FileModel> getProjectFiles(String projectId) {
        List<FileModel> files = new ArrayList<>();
        for (S3Object s3Object : s3Client.listObjectsV2(getProjectListRequest(projectId)).contents()) {
            if (s3Object.key().endsWith("/")) continue;

            FileModel fileModel = new FileModel();
            String fileName = getBaseName(s3Object.key());
            fileModel.setFile(fileName);
            fileModel.setSource(getFileContent(projectId, fileName));
            files.add(fileModel);
        }
        return files;
    }

    private static String getBaseName(String path) {
        return path.substring(path.lastIndexOf('/') + 1);
    }

    private ListObjectsV2Request getProjectListRequest(String projectId) {
        return ListObjectsV2Request.builder()
                .bucket(bucketName)
                .prefix(projectId + "/")
                .build();
    }

    @Override
    public boolean isProjectExists(String projectId) {
        return isFileExists(projectId, "index.page.xml");
    }

    private boolean isFileExists(String projectId, String file) {
        try {
            s3Client.headObject(HeadObjectRequest.builder()
                    .bucket(bucketName)
                    .key(getObjectId(projectId, file))
                    .build());
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        } catch (S3Exception e) {
            if (e.statusCode() == 404) {
                return false;
            }
            throw new IllegalStateException(e);
        }
    }

    private void createBucketIfNotExists() {
        try {
            s3Client.headBucket(HeadBucketRequest.builder().bucket(bucketName).build());
        } catch (NoSuchBucketException e) {
            s3Client.createBucket(CreateBucketRequest.builder().bucket(bucketName).build());
        }
    }
}
