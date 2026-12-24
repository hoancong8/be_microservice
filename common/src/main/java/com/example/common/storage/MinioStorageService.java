package com.example.common.storage;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.SetBucketPolicyArgs;

import java.io.InputStream;
import java.util.UUID;

/** Tiện ích upload file lên MinIO (S3-compatible) dùng chung cho các service có bật MinIO. */
public class MinioStorageService {

    private final MinioClient minioClient;
    private final MinioProperties props;
    private volatile boolean bucketReady = false;

    public MinioStorageService(MinioProperties props) {
        this.props = props;
        this.minioClient = MinioClient.builder()
                .endpoint(props.url())
                .credentials(props.accessKey(), props.secretKey())
                .build();
    }

    public StoredObject upload(String folder, String originalFilename, String contentType,
                               InputStream stream, long size) {
        if (size <= 0) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "File tải lên không được rỗng");
        }
        ensureBucket();

        String ext = extractExtension(originalFilename);
        String prefix = (folder != null && !folder.isBlank()) ? folder.replaceAll("^/+|/+$", "") + "/" : "";
        String objectKey = prefix + UUID.randomUUID() + ext;

        try {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(props.bucket())
                    .object(objectKey)
                    .stream(stream, size, -1)
                    .contentType(contentType != null ? contentType : "application/octet-stream")
                    .build());
        } catch (Exception ex) {
            throw new DomainException(DomainErrorType.SERVICE_UNAVAILABLE,
                    "Không thể lưu file lên MinIO: " + ex.getMessage());
        }

        String baseUrl = (props.publicUrl() != null && !props.publicUrl().isBlank())
                ? props.publicUrl().replaceAll("/+$", "")
                : props.url().replaceAll("/+$", "");
        String url = baseUrl + "/" + props.bucket() + "/" + objectKey;
        return new StoredObject(objectKey, url);
    }

    private void ensureBucket() {
        if (bucketReady) {
            return;
        }
        synchronized (this) {
            if (bucketReady) {
                return;
            }
            try {
                boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(props.bucket()).build());
                if (!exists) {
                    minioClient.makeBucket(MakeBucketArgs.builder().bucket(props.bucket()).build());
                }
                String publicReadPolicy = """
                        {
                          "Version": "2012-10-17",
                          "Statement": [
                            {
                              "Effect": "Allow",
                              "Principal": {"AWS": ["*"]},
                              "Action": ["s3:GetObject"],
                              "Resource": ["arn:aws:s3:::%s/*"]
                            }
                          ]
                        }
                        """.formatted(props.bucket());
                minioClient.setBucketPolicy(SetBucketPolicyArgs.builder()
                        .bucket(props.bucket())
                        .config(publicReadPolicy)
                        .build());
                bucketReady = true;
            } catch (Exception ex) {
                throw new DomainException(DomainErrorType.SERVICE_UNAVAILABLE,
                        "Không kết nối hoặc khởi tạo được bucket MinIO: " + ex.getMessage());
            }
        }
    }

    private String extractExtension(String filename) {
        if (filename == null) {
            return "";
        }
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return "";
        }
        String rawExt = filename.substring(dot);
        return rawExt.matches("\\.[a-zA-Z0-9]{1,10}") ? rawExt.toLowerCase() : "";
    }

    public record StoredObject(String objectKey, String url) {
    }
}
