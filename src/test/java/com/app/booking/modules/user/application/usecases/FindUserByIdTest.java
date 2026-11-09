package com.app.booking.modules.user.application.usecases;

import com.app.booking.modules.user.application.command.UserResult;
import com.app.booking.modules.user.domain.exception.UserNotFoundException;
import com.app.booking.modules.user.domain.model.Role;
import com.app.booking.modules.user.domain.model.User;
import com.app.booking.modules.user.domain.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class FindUserByIdTest {
    @Mock
    private UserRepository repo;

    @InjectMocks
    private FindByIdUseCase useCase;

    @Test
    void shouldReturnUserWhenExists() {
        UUID id = UUID.randomUUID();

        User user = new User();
        user.setId(id);
        user.setUsername("test");
        user.setEmail("test@email.com");
        user.setRole(Role.USER);

        when(repo.findById(id)).thenReturn(Optional.of(user));

        UserResult result = useCase.execute(id);

        assertNotNull(result);
        assertEquals(user.getUsername(), result.username());
        assertEquals(user.getId(), result.id());
        assertEquals(user.getEmail(), result.email());

        verify(repo).findById(id);
    }

    @Test
    void shouldThrowErrorWhenUserDoesNotExists() {
        UUID id = UUID.randomUUID();

        assertThrows(UserNotFoundException.class, () -> useCase.execute(id));

        verify(repo).findById(id);
    }
}
