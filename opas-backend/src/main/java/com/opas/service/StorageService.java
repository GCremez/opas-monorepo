package com.opas.service;

import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

@Service
public class StorageService {

    private static final Logger log = LoggerFactory.getLogger(StorageService.class);

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final String bucketName;

    public StorageService(S3Client s3Client, S3Presigner s3Presigner, @Value("${opas.s3.bucket}") String bucketName) {
        this.s3Client = s3Client;
        this.s3Presigner = s3Presigner;
        this.bucketName = bucketName;
    }

    /**
     * Generates a presigned PUT URL with a server-enforced content-length cap.
     * The {@code contentLength} is baked into the presigned request, so S3 itself
     * rejects any PUT whose Content-Length exceeds the declared size — the client
     * cannot lie or upload a larger file through this URL.
     *
     * @param key         S3 object key
     * @param contentType MIME type (set on the PUT so S3 stores it correctly)
     * @param contentLength exact file size in bytes — S3 will reject the PUT if the
     *                      actual Content-Length header differs
     * @param ttl         presigned URL time-to-live
     */
    public String generatePresignedUploadUrl(String key, String contentType, long contentLength, Duration ttl) {
        var objectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType(contentType)
                .contentLength(contentLength)
                .build();

        var presignRequest = PutObjectPresignRequest.builder()
                .putObjectRequest(objectRequest)
                .signatureDuration(ttl)
                .build();

        PresignedPutObjectRequest presigned = s3Presigner.presignPutObject(presignRequest);
        return presigned.url().toString();
    }

    public String generatePresignedDownloadUrl(String key, Duration ttl) {
        var objectRequest = GetObjectRequest.builder().bucket(bucketName).key(key).build();

        var presignRequest = software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest.builder()
                .getObjectRequest(objectRequest).signatureDuration(ttl).build();

        var presigned = s3Presigner.presignGetObject(presignRequest);
        return presigned.url().toString();
    }

    public byte[] getObjectBytes(String key) {
        ResponseBytes<?> bytes = s3Client
                .getObjectAsBytes(GetObjectRequest.builder().bucket(bucketName).key(key).build());
        return bytes.asByteArray();
    }

    /**
     * The first {@code length} bytes of an object (a ranged GET), to check what a file
     * really is without downloading all of it. Null when the object doesn't exist.
     */
    @Nullable
    public byte[] getObjectPrefix(String key, int length) {
        try {
            ResponseBytes<?> bytes = s3Client.getObjectAsBytes(GetObjectRequest.builder()
                    .bucket(bucketName).key(key).range("bytes=0-" + (length - 1)).build());
            return bytes.asByteArray();
        } catch (software.amazon.awssdk.services.s3.model.NoSuchKeyException e) {
            return null;
        }
    }

    /**
     * HEAD the S3 object to retrieve its actual stored metadata (size, content-type)
     * without downloading the bytes. Returns null if the object doesn't exist.
     * Used at confirm time to verify the client's declared metadata matches reality.
     */
    @Nullable
    public HeadObjectResponse headObject(String key) {
        try {
            return s3Client.headObject(HeadObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build());
        } catch (software.amazon.awssdk.services.s3.model.NoSuchKeyException e) {
            return null;
        }
    }

    /**
     * Best-effort removal of a stored object. Deletion of the owning DB rows (a
     * document or a whole account) must not be held hostage to object storage: a
     * transient S3 error or an already-missing key would otherwise roll back the
     * caller's transaction and leave the user unable to delete their data at all.
     * A leftover object is reclaimable by a bucket lifecycle rule; a blocked
     * account deletion is a GDPR problem. So we log and swallow storage failures.
     */
    public void deleteObject(String key) {
        try {
            s3Client.deleteObject(DeleteObjectRequest.builder().bucket(bucketName).key(key).build());
        } catch (RuntimeException e) {
            log.warn("Failed to delete S3 object {} (continuing anyway): {}", key, e.toString());
        }
    }

    public String getBucketName() {
        return bucketName;
    }
}
