package com.storysphere.application.service;

import com.storysphere.domain.exception.BusinessRuleViolationException;
import com.storysphere.domain.model.WatchParty;
import com.storysphere.domain.model.WatchPartyAttendee;
import com.storysphere.domain.repository.WatchPartyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WatchPartyServiceTest {

    @Mock
    private WatchPartyRepository watchPartyRepository;

    @InjectMocks
    private WatchPartyService watchPartyService;

    @Test
    void createRejectsStartTimesInThePast() {
        assertThrows(BusinessRuleViolationException.class, () -> watchPartyService.create(
                "Arrival", null, Instant.now().minusSeconds(1), 7L, "Reader"
        ));

        verifyNoInteractions(watchPartyRepository);
    }

    @Test
    void onlyAttendeesCanPostMessages() {
        WatchParty party = partyWithHostAttending();
        when(watchPartyRepository.findById(12L)).thenReturn(Optional.of(party));

        assertThrows(BusinessRuleViolationException.class,
                () -> watchPartyService.addMessage(12L, 8L, "Looking forward to it"));

        verify(watchPartyRepository, never()).addMessage(12L, 8L, "Looking forward to it");
    }

    @Test
    void hostCannotLeaveTheirOwnParty() {
        when(watchPartyRepository.findById(12L)).thenReturn(Optional.of(partyWithHostAttending()));

        assertThrows(BusinessRuleViolationException.class, () -> watchPartyService.leave(12L, 7L));

        verify(watchPartyRepository, never()).removeAttendee(12L, 7L);
    }

    private static WatchParty partyWithHostAttending() {
        return new WatchParty(
                12L, "Arrival", null, Instant.now().plusSeconds(3600), 7L, "Host",
                List.of(new WatchPartyAttendee(7L, "Host")), List.of(), Instant.now()
        );
    }
}
