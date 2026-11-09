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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class FindUserByEmailTest {
    @Mock
    private UserRepository repo;

    @InjectMocks
    private FindUserByEmailUseCase useCase;

    @Test
    void shouldReturnUserWhenEmailExists() {
        UUID id = UUID.randomUUID();

        User user = new User();

        user.setId(id);
        user.setUsername("test");
        user.setRole(Role.USER);
        user.setEmail("test@email.com");

        when(repo.findByEmail("test@email.com")).thenReturn(
                Optional.of(user)
        );

        UserResult result = useCase.execute("test@email.com");

        assertEquals(id, result.id());
        assertEquals("test", result.username());
        assertEquals("test@email.com", result.email());
        assertEquals(Role.USER, result.role());

        verify(repo).findByEmail("test@email.com");
    }

    @Test
    void shouldReturnEmptyWhenUserNotExists() {
        when(repo.findByEmail("unknow@email.com")).thenReturn(
                Optional.empty()
        );

        assertThrows(UserNotFoundException.class, () -> useCase.execute("unknow@email.com"));

        verify(repo).findByEmail("unknow@email.com");
    }
}
