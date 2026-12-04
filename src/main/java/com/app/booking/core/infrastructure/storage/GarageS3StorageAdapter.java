package com.app.booking.core.infrastructure.storage;

import com.app.booking.core.application.port.out.FileStorage;
import com.app.booking.core.infrastructure.image.ImageOptimizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class GarageS3StorageAdapter implements FileStorage {
    private final S3Client s3Client;
    private final S3StorageProperties properties;
    private final ImageOptimizationService imageOptimizationService;


    @Override
    public void uploads(String key, byte[] content, String contentType) {
        try {

            if (content == null || content.length == 0) {
                throw new IllegalArgumentException("File cannot be empty");
            }

            if (contentType != null && contentType.startsWith("image/")) {
                content = imageOptimizationService.optimize(content);

                contentType = "image/jpeg";
            }

            var request = PutObjectRequest.builder()
                    .bucket(properties.bucket())
                    .key(key)
                    .contentType(contentType)
                    .contentLength((long) content.length)
                    .build();

            s3Client.putObject(request, RequestBody.fromBytes(content));
        } catch (IOException e) {
            throw new RuntimeException("Failed to optimize image", e);
        }
    }

    @Override
    public byte[] download(String key) {
        var request = GetObjectRequest.builder()
                .bucket(properties.bucket())
                .key(key)
                .build();

        return s3Client.getObjectAsBytes(request).asByteArray();
    }

    @Override
    public void delete(String key) {
        var request = DeleteObjectRequest.builder()
                .bucket(properties.bucket())
                .key(key)
                .build();
        s3Client.deleteObject(request);
    }
}
