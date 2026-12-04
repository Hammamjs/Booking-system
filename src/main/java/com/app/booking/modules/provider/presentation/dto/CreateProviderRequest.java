package com.app.booking.modules.provider.presentation.dto;

import com.app.booking.modules.provider.domain.model.Type;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

public record CreateProviderRequest(

        @NotNull(message = "Provider service type is required")
        Type type,

        @NotNull(message = "Profile image is required")
        MultipartFile profileImage,

        @NotBlank(message = "Title cannot be missing")
        @Size(max = 150, message = "Title must not exceed 150 characters")
        String title,

        @NotBlank(message = "Description cannot be empty")
        String description,

        @NotBlank(message = "Provider contact email is required")
        @Email(message = "Invalid email address")
        String contactEmail

) {
}