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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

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
        User user1 = new User();
        User user2 = new User();

        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();

        user1.setId(id1);
        user1.setEmail("user1@gmail.com");
        user1.setUsername("user1");
        user1.setRole(Role.USER);

        user2.setId(id2);
        user2.setEmail("user2@gmail.com");
        user2.setUsername("user2");
        user2.setRole(Role.ADMIN);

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

        assertEquals(id1, results.content().getFirst().id());
        assertEquals("user1", results.content().getFirst().username());

        assertEquals(id2, results.content().getLast().id());
        assertEquals("user2", results.content().getLast().username());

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
