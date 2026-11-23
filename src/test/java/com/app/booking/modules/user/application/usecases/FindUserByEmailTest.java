package com.app.booking.modules.user.application.usecases;

import com.app.booking.modules.user.api.dtos.UserResult;
import com.app.booking.modules.user.api.exception.UserNotFoundException;
import com.app.booking.modules.user.domain.model.Role;
import com.app.booking.modules.user.domain.model.User;
import com.app.booking.modules.user.domain.repository.UserRepository;
import com.app.booking.modules.user.domain.valueObjects.Email;
import com.app.booking.modules.user.domain.valueObjects.Username;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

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

        User user = User.create(new Username("test"), new Email("test@gmail.com"), Role.USER);

        when(repo.findByEmail("test@email.com")).thenReturn(
                Optional.of(user)
        );

        UserResult result = useCase.execute("test@email.com");

        assertEquals(user.getId().value(), result.id());
        assertEquals(user.getUsername().value(), result.username());
        assertEquals(user.getEmail().value(), result.email());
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
