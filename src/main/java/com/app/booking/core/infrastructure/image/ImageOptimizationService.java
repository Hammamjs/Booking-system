package com.app.booking.core.infrastructure.image;

import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class ImageOptimizationService {
    public byte[] optimize(byte[] originalImage) throws IOException {

        if (originalImage == null || originalImage.length == 0) {
            throw new IllegalArgumentException("Image cannot be empty");
        }


        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Thumbnails.of(new ByteArrayInputStream(originalImage))
                    .size(512, 512)
                    .outputFormat("jpg")
                    .outputQuality(0.8)
                    .toOutputStream(output);
            return output.toByteArray();
        }

    }
}
