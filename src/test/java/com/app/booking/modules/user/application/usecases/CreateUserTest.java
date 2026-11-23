package com.app.booking.modules.user.application.usecases;

import com.app.booking.modules.user.api.command.CreateUserCommand;
import com.app.booking.modules.user.api.dtos.UserResult;
import com.app.booking.modules.user.api.exception.EmailAlreadyExistException;
import com.app.booking.modules.user.domain.model.Role;
import com.app.booking.modules.user.domain.model.User;
import com.app.booking.modules.user.domain.repository.UserRepository;
import com.app.booking.modules.user.domain.valueObjects.Email;
import com.app.booking.modules.user.domain.valueObjects.UserId;
import com.app.booking.modules.user.domain.valueObjects.Username;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CreateUserTest {
    @Mock
    private UserRepository repo;

    @InjectMocks
    private CreateUserUseCase useCase;

    @Test
    void shouldCreateUserSuccessfully() {
        CreateUserCommand command = new CreateUserCommand("test@email.com", "test", Role.USER);

        UUID id = UUID.randomUUID();

        when(repo.findByEmail(command.email())).thenReturn(Optional.empty());

        when(repo.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(new UserId(id));
            return user;
        });

        UserResult result = useCase.execute(command);

        assertNotNull(result);

        assertEquals("test", result.username());
        assertEquals("test@email.com", result.email());
        assertEquals(id, result.id());
        assertEquals(Role.USER, result.role());

        verify(repo).findByEmail(command.email());
        verify(repo).save(any(User.class));
    }


    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {
        CreateUserCommand command = new CreateUserCommand(
                "test@email.com",
                "test",
                Role.USER
        );

        User existingUser = User.create(new Username("test"), new Email("test@gmail.com"), Role.USER);

        when(repo.findByEmail(command.email())).thenReturn(Optional.of(existingUser));

        assertThrows(EmailAlreadyExistException.class, () -> useCase.execute(command));

        verify(repo, never()).save(any(User.class));
    }

    @Test
    void shouldSaveUserWithCorrectData() {
        CreateUserCommand command = new CreateUserCommand("test@email.com", "test", Role.USER);

        when(repo.findByEmail(command.email())).thenReturn(
                Optional.empty()
        );

        when(repo.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        useCase.execute(command);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);

        verify(repo).save(captor.capture());

        User savedEntity = captor.getValue();

        assertEquals("test", savedEntity.getUsername().value());
        assertEquals("test@email.com", savedEntity.getEmail().value());
        assertEquals(Role.USER, savedEntity.getRole());
    }
}
