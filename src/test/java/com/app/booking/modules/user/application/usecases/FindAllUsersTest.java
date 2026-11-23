package com.app.booking.modules.user.application.usecases;

import com.app.booking.core.domain.pagination.PaginationRequest;
import com.app.booking.core.domain.pagination.PaginationResult;
import com.app.booking.core.domain.pagination.SortDirection;
import com.app.booking.modules.user.api.dtos.UserResult;
import com.app.booking.modules.user.domain.model.Role;
import com.app.booking.modules.user.domain.model.User;
import com.app.booking.modules.user.domain.model.UserSearchCriteria;
import com.app.booking.modules.user.domain.model.UserSearchQuery;
import com.app.booking.modules.user.domain.repository.UserRepository;
import com.app.booking.modules.user.domain.valueObjects.Email;
import com.app.booking.modules.user.domain.valueObjects.Username;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class FindAllUsersTest {
    @Mock
    private UserRepository repo;

    @InjectMocks
    private FindAllUsersUseCase useCase;

    @Test
    void shouldReturnAllUsers() {
        User user1 = User.create(new Username("user1"), new Email("user1@gmail.com"), Role.USER);

        User user2 = User.create(new Username("user2"), new Email("user2@gmail.com"), Role.ADMIN);


        var criteria = new UserSearchCriteria(null, false);

        var pagination = new PaginationRequest(0, 10, "createdAt", SortDirection.DESC);

        var query = new UserSearchQuery(criteria, pagination);

        when(repo.findAll(criteria, pagination)).thenReturn(new PaginationResult<>(
                List.of(user1, user2),
                2,
                1,
                0,
                10,
                true,
                true,
                false
        ));

        PaginationResult<UserResult> results = useCase.execute(query);


        assertNotNull(results);
        assertEquals(2, results.content().size());

        assertEquals(user1.getId().value(), results.content().getFirst().id());
        assertEquals(user1.getUsername().value(), results.content().getFirst().username());

        assertEquals(user2.getId().value(), results.content().getLast().id());
        assertEquals(user2.getUsername().value(), results.content().getLast().username());

        assertEquals(2, results.totalElements());
        assertEquals(1, results.totalPages());
        assertEquals(10, results.size());

        assertTrue(results.first());
        assertTrue(results.last());
        assertFalse(results.empty());

        verify(repo).findAll(criteria, pagination);
    }

    @Test
    void shouldReturnEmptyArrayWhenNoUsersExists() {

        var criteria = new UserSearchCriteria(null, false);

        var pagination = new PaginationRequest(0, 10, "createdAt", SortDirection.DESC);

        var query = new UserSearchQuery(criteria, pagination);

        when(repo.findAll(criteria, pagination)).thenReturn(new PaginationResult<>(
                List.of(),
                0,
                0,
                0,
                10,
                true,
                true,
                true
        ));


        PaginationResult<UserResult> results = useCase.execute(query);

        assertNotNull(results);
        assertTrue(results.content().isEmpty());
        assertEquals(0, results.totalElements());
        assertEquals(0, results.totalPages());
        assertTrue(results.empty());

        verify(repo).findAll(criteria, pagination);
    }


}
