package com.app.booking.modules.user.domain.repository;

import com.app.booking.core.domain.pagination.PaginationRequest;
import com.app.booking.core.domain.pagination.PaginationResult;
import com.app.booking.modules.user.domain.model.User;
import com.app.booking.modules.user.domain.model.UserSearchCriteria;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository {
    User save(User user);

    Optional<User> findByEmail(String email);

    Optional<User> findById(UUID id);

    void deleteById(UUID id);

    PaginationResult<User> findAll(
            UserSearchCriteria criteria,
            PaginationRequest pagination
    );

    boolean existsByEmail(String email);
}
