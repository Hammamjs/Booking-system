package com.app.booking.modules.provider.application.usecases;

import com.app.booking.core.domain.pagination.PaginationResult;
import com.app.booking.modules.provider.application.mapper.ProviderResultMapper;
import com.app.booking.modules.provider.application.result.ProviderResult;
import com.app.booking.modules.provider.domain.model.Provider;
import com.app.booking.modules.provider.domain.model.ProviderSearchQuery;
import com.app.booking.modules.provider.domain.repository.ProviderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FindProvidersUseCaseTest {

    @Mock
    private ProviderRepository repository;

    @Mock
    private ProviderResultMapper mapper;

    @InjectMocks
    private FindProvidersUseCase useCase;

    @Test
    void execute_shouldReturnMappedPaginationResult() {
        // Arrange
        ProviderSearchQuery query = mock(ProviderSearchQuery.class);
        Provider provider1 = mock(Provider.class);
        Provider provider2 = mock(Provider.class);
        ProviderResult result1 = mock(ProviderResult.class);
        ProviderResult result2 = mock(ProviderResult.class);

        PaginationResult<Provider> repositoryResult = new PaginationResult<>(
                List.of(provider1, provider2),
                2L,
                1,
                0,
                10,
                true,
                true,
                false
        );

        when(repository.findAll(query)).thenReturn(repositoryResult);
        when(mapper.toResult(provider1)).thenReturn(result1);
        when(mapper.toResult(provider2)).thenReturn(result2);

        // Act
        PaginationResult<ProviderResult> response = useCase.execute(query);

        // Assert
        assertThat(response.content()).containsExactly(result1, result2);
        assertThat(response.totalElements()).isEqualTo(2L);
        assertThat(response.totalPages()).isEqualTo(1);
        assertThat(response.page()).isZero();
        assertThat(response.size()).isEqualTo(10);
        assertThat(response.first()).isTrue();
        assertThat(response.last()).isTrue();
        assertThat(response.empty()).isFalse();

        verify(repository).findAll(query);
        verify(mapper).toResult(provider1);
        verify(mapper).toResult(provider2);
        verifyNoMoreInteractions(repository, mapper);
    }

    @Test
    void execute_whenNoProvidersFound_shouldReturnEmptyPaginationResult() {
        // Arrange
        ProviderSearchQuery query = mock(ProviderSearchQuery.class);
        PaginationResult<Provider> emptyResult = new PaginationResult<>(
                List.of(),
                0L,
                0,
                0,
                10,
                true,
                true,
                true
        );

        when(repository.findAll(query)).thenReturn(emptyResult);

        // Act
        PaginationResult<ProviderResult> response = useCase.execute(query);

        // Assert
        assertThat(response.content()).isEmpty();
        assertThat(response.totalElements()).isZero();
        assertThat(response.empty()).isTrue();

        verify(repository).findAll(query);
        verifyNoInteractions(mapper);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void execute_whenCommandIsNull_shouldThrowNullPointerException() {
        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(null))
                .isInstanceOf(NullPointerException.class);

        verifyNoInteractions(repository, mapper);
    }

    @Test
    void execute_whenRepositoryThrowsException_shouldPropagateException() {
        // Arrange
        ProviderSearchQuery query = mock(ProviderSearchQuery.class);
        RuntimeException dbError = new RuntimeException("Query failed");
        doThrow(dbError).when(repository).findAll(query);

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(query))
                .isSameAs(dbError);

        verify(repository).findAll(query);
        verifyNoInteractions(mapper);
    }
}