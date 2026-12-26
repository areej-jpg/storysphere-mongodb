package com.storysphere.application.service;

import com.storysphere.domain.exception.BusinessRuleViolationException;
import com.storysphere.domain.exception.ResourceNotFoundException;
import com.storysphere.domain.model.LibrarySummary;
import com.storysphere.domain.repository.LibraryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LibraryServiceTest {

    @Mock
    private LibraryRepository libraryRepository;

    @InjectMocks
    private LibraryService libraryService;

    @Test
    void createRejectsBlankNamesBeforePersistence() {
        assertThrows(BusinessRuleViolationException.class,
                () -> libraryService.create(4L, "  ", null, false));

        verifyNoInteractions(libraryRepository);
    }

    @Test
    void usersCannotAddItemsToAnotherUsersLibrary() {
        when(libraryRepository.findOwnedById(4L, 12L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> libraryService.addWork(4L, 12L, 8L, null));

        verify(libraryRepository, never()).addWork(4L, 12L, 8L, null);
    }

    @Test
    void addingRequiresExactlyOneCatalogWork() {
        when(libraryRepository.findOwnedById(4L, 12L))
                .thenReturn(Optional.of(new LibrarySummary(12L, "Shelf", null, false, 0, List.of())));

        assertThrows(BusinessRuleViolationException.class,
                () -> libraryService.addWork(4L, 12L, 8L, 9L));

        verify(libraryRepository, never()).addWork(4L, 12L, 8L, 9L);
    }
}
