package com.app.booking.core.infrastructure.storage;

import com.app.booking.core.application.port.out.GarageUrl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class GarageUrlService implements GarageUrl {

    private final S3StorageProperties properties;
    private final S3Presigner s3Presigner;

    public String generateUrl(String key) {
        var request = GetObjectRequest.builder()
                .bucket(properties.bucket())
                .key(key)
                .build();

        var presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(30))
                .getObjectRequest(request)
                .build();

        return s3Presigner.presignGetObject(presignRequest).url().toString();
    }

}
