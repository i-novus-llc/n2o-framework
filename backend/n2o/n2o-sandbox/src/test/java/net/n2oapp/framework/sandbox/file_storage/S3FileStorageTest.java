package net.n2oapp.framework.sandbox.file_storage;

import net.n2oapp.framework.sandbox.file_storage.model.ProjectFileName;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.awscore.exception.AwsErrorDetails;
import software.amazon.awssdk.awscore.exception.AwsServiceException;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.http.AbortableInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Response;
import software.amazon.awssdk.services.s3.model.NoSuchBucketException;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.model.S3Object;
import software.amazon.awssdk.services.s3.paginators.ListObjectsV2Iterable;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class S3FileStorageTest {

    private final S3Client client = mock(S3Client.class);
    private final S3FileStorage storage = new S3FileStorage(client, "sandbox");

    @Test
    void listsNFileNamesInOneCallWithoutDownloadingThem() {
        ListObjectsV2Request request = stubPaginator();
        final int N = 50;
        List<String> fileNames = IntStream.rangeClosed(1, N)
                .mapToObj("page%02d.page.xml"::formatted)
                .toList();
        List<S3Object> objects = fileNames.stream()
                .map(name -> S3Object.builder().key("project/" + name).build())
                .toList();
        when(client.listObjectsV2(any(ListObjectsV2Request.class)))
                .thenReturn(ListObjectsV2Response.builder().contents(objects).build());

        assertEquals(fileNames.stream().map(ProjectFileName::new).toList(), storage.getProjectFileNames("project"));
        verify(client).listObjectsV2(matchingRequest(request));
        verify(client).listObjectsV2(any(ListObjectsV2Request.class));
        verify(client, never()).headObject(any(HeadObjectRequest.class));
        verify(client, never()).getObject(any(GetObjectRequest.class), anyTransformer());
    }

    @Test
    void listsAllPagesAndKeepsRelativePaths() {
        ListObjectsV2Request request = stubPaginator();
        ListObjectsV2Request nextPage = request.toBuilder().continuationToken("next").build();
        ListObjectsV2Response firstResponse = ListObjectsV2Response.builder()
                .isTruncated(true)
                .nextContinuationToken("next")
                .contents(S3Object.builder().key("project/").build(),
                        S3Object.builder().key("project/a/").build(),
                        S3Object.builder().key("project/a/example.xml").build())
                .build();
        ListObjectsV2Response secondResponse = ListObjectsV2Response.builder()
                .contents(S3Object.builder().key("project/b/example.xml").build(),
                        S3Object.builder().key("project/messages/archive.properties").build())
                .build();
        when(client.listObjectsV2(any(ListObjectsV2Request.class))).thenReturn(firstResponse, secondResponse);

        assertEquals(List.of(new ProjectFileName("example.xml", "a/example.xml"),
                new ProjectFileName("example.xml", "b/example.xml"),
                new ProjectFileName("archive.properties", "messages/archive.properties")),
                storage.getProjectFileNames("project"));
        verify(client).listObjectsV2(matchingRequest(request));
        verify(client).listObjectsV2(matchingRequest(nextPage));
        verify(client, times(2)).listObjectsV2(any(ListObjectsV2Request.class));
        verify(client, never()).headObject(any(HeadObjectRequest.class));
        verify(client, never()).getObject(any(GetObjectRequest.class), anyTransformer());
    }

    @Test
    void returnsAnEmptyListForAnEmptyProject() {
        ListObjectsV2Request request = stubPaginator();
        when(client.listObjectsV2(any(ListObjectsV2Request.class))).thenReturn(ListObjectsV2Response.builder().build());

        assertEquals(List.of(), storage.getProjectFileNames("project"));
        verify(client).listObjectsV2(matchingRequest(request));
    }

    @Test
    void readsUtf8ContentWithoutHeadObject() {
        GetObjectRequest request = GetObjectRequest.builder().bucket("sandbox").key("project/dir/example.xml").build();
        byte[] content = "Пример".getBytes(StandardCharsets.UTF_8);
        when(client.getObject(eq(request), anyTransformer())).thenReturn(new ResponseInputStream<>(
                GetObjectResponse.builder().build(), AbortableInputStream.create(new ByteArrayInputStream(content))));

        assertEquals("Пример", storage.getFileContent("project", "dir/example.xml"));
        verify(client).getObject(eq(request), anyTransformer());
        verify(client, never()).headObject(any(HeadObjectRequest.class));
    }

    @Test
    void returnsNullWhenGetObjectReportsNoSuchKey() {
        when(client.getObject(any(GetObjectRequest.class), anyTransformer()))
                .thenThrow(NoSuchKeyException.builder().statusCode(404).build());

        assertNull(storage.getFileContent("project", "missing.xml"));
        verify(client, never()).headObject(any(HeadObjectRequest.class));
    }

    @Test
    void distinguishesMissingObjectsFromStorageFailures() {
        AwsServiceException forbidden = S3Exception.builder().statusCode(403).build();
        NoSuchBucketException missingBucket = NoSuchBucketException.builder().statusCode(404).build();
        AwsServiceException unavailable = S3Exception.builder().statusCode(503).build();
        when(client.getObject(any(GetObjectRequest.class), anyTransformer()))
                .thenThrow(S3Exception.builder().statusCode(404).build(), forbidden, missingBucket, unavailable);

        assertNull(storage.getFileContent("project", "missing.xml"));
        assertSame(forbidden, assertThrows(S3Exception.class, () -> storage.getFileContent("project", "forbidden.xml")));
        assertSame(missingBucket, assertThrows(S3Exception.class, () -> storage.getFileContent("project", "missing-bucket.xml")));
        assertSame(unavailable, assertThrows(S3Exception.class, () -> storage.getFileContent("project", "unavailable.xml")));
    }

    @Test
    void preservesExplicitInfrastructureErrorsWithStatus404() {
        AwsServiceException missingAccessPoint = S3Exception.builder()
                .awsErrorDetails(AwsErrorDetails.builder().errorCode("NoSuchAccessPoint").build())
                .statusCode(404)
                .build();
        when(client.getObject(any(GetObjectRequest.class), anyTransformer())).thenThrow(missingAccessPoint);

        assertSame(missingAccessPoint, assertThrows(S3Exception.class,
                () -> storage.getFileContent("project", "example.xml")));
    }

    @Test
    void checksForProjectIndexWithoutDownloadingIt() {
        assertTrue(storage.isProjectExists("project"));
        verify(client).headObject(HeadObjectRequest.builder().bucket("sandbox").key("project/index.page.xml").build());
        verify(client, never()).getObject(any(GetObjectRequest.class), anyTransformer());
    }

    private ListObjectsV2Request stubPaginator() {
        ListObjectsV2Request request = ListObjectsV2Request.builder().bucket("sandbox").prefix("project/").build();
        when(client.listObjectsV2Paginator(request)).thenReturn(new ListObjectsV2Iterable(client, request));
        return request;
    }

    private static ResponseTransformer<GetObjectResponse, ResponseInputStream<GetObjectResponse>> anyTransformer() {
        return any();
    }

    private static ListObjectsV2Request matchingRequest(ListObjectsV2Request request) {
        return argThat(request::equalsBySdkFields);
    }
}
