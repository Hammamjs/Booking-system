package com.app.booking.modules.user.application.usecases;

import com.app.booking.modules.user.domain.exception.UserNotFoundException;
import com.app.booking.modules.user.domain.model.User;
import com.app.booking.modules.user.domain.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteUserByIdTest {

    @Mock
    UserRepository repo;

    @InjectMocks
    DeleteUserByIdUseCase useCase;

    @Test
    void shouldSoftDeleteUserWhenUserExists() {
        UUID id = UUID.randomUUID();
        User user = mock(User.class);

        when(repo.findById(id)).thenReturn(Optional.of(user));

        assertDoesNotThrow(() -> useCase.execute(id));

        verify(repo).findById(id);
        verify(user).setDeleted(true);
        verify(user).setDeletedAt(any());

        verify(repo, never()).deleteById(any());
    }

    @Test
    void shouldThrowErrorWhenUserDoesNotExist() {
        UUID id = UUID.randomUUID();

        when(repo.findById(id)).thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> useCase.execute(id)
        );

        verify(repo).findById(id);
        verify(repo, never()).deleteById(any());
    }
}