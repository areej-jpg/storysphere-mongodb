package com.storysphere.application.service;

import com.storysphere.domain.exception.BusinessRuleViolationException;
import com.storysphere.domain.exception.ResourceNotFoundException;
import com.storysphere.domain.repository.ProfileRepository;
import com.storysphere.domain.repository.TasteMatchRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TasteMatchServiceTest {

    @Mock
    private ProfileRepository profileRepository;

    @Mock
    private TasteMatchRepository tasteMatchRepository;

    @InjectMocks
    private TasteMatchService tasteMatchService;

    @Test
    void usersCannotCompareWithThemselves() {
        assertThrows(BusinessRuleViolationException.class,
                () -> tasteMatchService.compare(5L, 5L));

        verifyNoInteractions(profileRepository, tasteMatchRepository);
    }

    @Test
    void comparisonRequiresAnExistingTargetProfile() {
        when(profileRepository.findIdentity(9L)).thenReturn(java.util.Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> tasteMatchService.compare(5L, 9L));

        verify(tasteMatchRepository, never()).compare(5L, 9L);
    }
}
