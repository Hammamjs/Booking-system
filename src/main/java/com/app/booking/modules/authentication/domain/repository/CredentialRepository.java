package com.app.booking.modules.authentication.domain.repository;

import com.app.booking.modules.authentication.domain.model.Credential;

import java.util.Optional;
import java.util.UUID;

public interface CredentialRepository {
    Optional<Credential> findByUserId(UUID id);

    Credential save(Credential credential);

}
