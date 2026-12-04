package com.app.booking.modules.provider.domain.model;

import com.app.booking.modules.provider.domain.exception.InvalidValueException;
import com.app.booking.modules.provider.domain.exception.ProviderAlreadyApprovedException;
import com.app.booking.modules.provider.domain.exception.ProviderError;
import com.app.booking.modules.provider.domain.valueObject.ProviderId;
import com.app.booking.modules.provider.domain.valueObject.UserId;

import java.time.Instant;
import java.util.Objects;

public class Provider {
    private final ProviderId id;
    private final UserId ownerUserId;
    private final Type type;
    private final Instant createdAt;
    private String title;
    private String description;
    private String contactEmail;
    private String profileImgKey;
    private Instant approvedAt;
    private Instant updatedAt;

    private Provider(
            ProviderId id,
            UserId ownerUserId,
            Type type,
            String title,
            String description,
            String contactEmail,
            String imgKey
    ) {
        this.id = Objects.requireNonNull(id);
        this.ownerUserId = Objects.requireNonNull(ownerUserId);
        this.type = Objects.requireNonNull(type);
        this.title = requireNotBlank(title, ProviderError.NULL_OR_BLANK_TITLE);
        this.description = requireNotBlank(description, ProviderError.NULL_OR_BLANK_DESCRIPTION);
        this.contactEmail = requireNotBlank(contactEmail, ProviderError.NULL_OR_BLANK_EMAIL);
        this.profileImgKey = requireNotBlank(imgKey, ProviderError.NULL_OR_BLANK_PROFILE);

        this.approvedAt = null;
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    private Provider(
            ProviderId id,
            UserId ownerUserId,
            Type type,
            String title,
            String description,
            String contactEmail,
            String imgKey,
            Instant createdAt,
            Instant approvedAt,
            Instant updatedAt
    ) {
        this.id = Objects.requireNonNull(id);
        this.ownerUserId = Objects.requireNonNull(ownerUserId);
        this.type = Objects.requireNonNull(type);
        this.title = requireNotBlank(title, ProviderError.NULL_OR_BLANK_TITLE);
        this.description = requireNotBlank(description, ProviderError.NULL_OR_BLANK_DESCRIPTION);
        this.contactEmail = requireNotBlank(contactEmail, ProviderError.NULL_OR_BLANK_EMAIL);
        this.profileImgKey = requireNotBlank(imgKey, ProviderError.NULL_OR_BLANK_PROFILE);
        this.approvedAt = approvedAt;
        this.updatedAt = Objects.requireNonNull(updatedAt);
        this.createdAt = Objects.requireNonNull(createdAt);
    }

    public static Provider create(
            UserId ownerUserId,
            Type type,
            String title,
            String description,
            String contactEmail,
            String imgKey
    ) {
        return new Provider(
                ProviderId.generate(),
                ownerUserId,
                type,
                title,
                description,
                contactEmail,
                imgKey
        );
    }

    public static Provider reconstitute(
            ProviderId id,
            UserId ownerUserId,
            Type type,
            String title,
            String description,
            String contactEmail,
            String imgKey,
            Instant createdAt,
            Instant approvedAt,
            Instant updatedAt
    ) {
        return new Provider(
                id,
                ownerUserId,
                type,
                title,
                description,
                contactEmail,
                imgKey,
                createdAt,
                approvedAt,
                updatedAt
        );
    }

    private static String requireNotBlank(String value, ProviderError error) {
        if (value == null || value.isBlank()) {
            throw new InvalidValueException(error);
        }
        return value.trim();
    }

    // setter
    public void updateTitle(String title) {
        this.title = requireNotBlank(title, ProviderError.NULL_OR_BLANK_TITLE);
        markAsUpdated();
    }

    public void updateContactEmail(String email) {
        this.contactEmail = requireNotBlank(email, ProviderError.NULL_OR_BLANK_EMAIL);
        markAsUpdated();
    }

    public void updateDescription(String description) {


        this.description = requireNotBlank(description, ProviderError.NULL_OR_BLANK_DESCRIPTION);

        markAsUpdated();
    }

    public void updateProfileImgKey(String imgKey) {

        this.profileImgKey = requireNotBlank(imgKey, ProviderError.NULL_OR_BLANK_PROFILE);

        markAsUpdated();
    }

    public void approve() {
        if (approvedAt != null) {
            throw new ProviderAlreadyApprovedException();
        }
        this.approvedAt = Instant.now();
        markAsUpdated();
    }

    // Getter
    public ProviderId getId() {
        return id;
    }

    public UserId getOwnerUserId() {
        return ownerUserId;
    }

    public Type getType() {
        return type;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public String getProfileImgKey() {
        return profileImgKey;
    }

    public Instant getApprovedAt() {
        return approvedAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    private void markAsUpdated() {
        this.updatedAt = Instant.now();
    }
}
