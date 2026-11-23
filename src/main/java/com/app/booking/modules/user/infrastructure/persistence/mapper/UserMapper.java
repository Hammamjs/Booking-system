package com.app.booking.modules.user.infrastructure.persistence.mapper;

import com.app.booking.modules.user.domain.model.User;
import com.app.booking.modules.user.domain.valueObjects.Email;
import com.app.booking.modules.user.domain.valueObjects.UserId;
import com.app.booking.modules.user.domain.valueObjects.Username;
import com.app.booking.modules.user.infrastructure.persistence.entity.UserJpaEntity;

public class UserMapper {
    public static User toDomain(UserJpaEntity entity) {
        return User.reconstitute(
                new UserId(entity.getId()),
                new Username(entity.getUsername()),
                new Email(entity.getEmail()),
                entity.getRole(),
                entity.isDeleted(),
                entity.isEmailVerified(),
                entity.getEmailVerifiedAt(),
                entity.getDeletedAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public static UserJpaEntity tojPA(User user) {
        UserJpaEntity entity = new UserJpaEntity();

        entity.setId(user.getId().value());
        entity.setUsername(user.getUsername().value());
        entity.setEmail(user.getEmail().value());
        entity.setRole(user.getRole());
        entity.setDeleted(user.isDeleted());
        entity.setEmailVerifiedAt(user.getEmailVerifiedAt());
        entity.setEmailVerified(user.getEmailVerified());
        entity.setDeletedAt(user.getDeletedAt());

        return entity;
    }
}
