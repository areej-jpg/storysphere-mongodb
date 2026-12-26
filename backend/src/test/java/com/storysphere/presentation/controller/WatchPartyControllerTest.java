package com.storysphere.presentation.controller;

import com.storysphere.application.service.WatchPartyService;
import com.storysphere.domain.model.User;
import com.storysphere.domain.model.WatchParty;
import com.storysphere.domain.model.WatchPartyAttendee;
import com.storysphere.domain.model.WatchPartyMessage;
import com.storysphere.presentation.dto.WatchPartyResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WatchPartyControllerTest {

    @Mock
    private WatchPartyService watchPartyService;

    @InjectMocks
    private WatchPartyController watchPartyController;

    @Test
    void hidesDiscussionFromNonAttendees() {
        when(watchPartyService.listUpcoming()).thenReturn(List.of(party()));

        WatchPartyResponse response = watchPartyController.list(null).getBody().getFirst();

        assertEquals(0, response.messages().size());
    }

    @Test
    void returnsDiscussionToAttendees() {
        when(watchPartyService.listUpcoming()).thenReturn(List.of(party()));
        User attendee = User.builder()
                .id(8L)
                .username("guest")
                .email("guest@example.test")
                .passwordHash("unused")
                .build();

        WatchPartyResponse response = watchPartyController.list(attendee).getBody().getFirst();

        assertEquals(1, response.messages().size());
    }

    private static WatchParty party() {
        return new WatchParty(
                12L,
                "Arrival",
                null,
                Instant.now().plusSeconds(3600),
                7L,
                "Host",
                List.of(new WatchPartyAttendee(7L, "Host"), new WatchPartyAttendee(8L, "Guest")),
                List.of(new WatchPartyMessage(5L, 7L, "Host", "Welcome!", Instant.now())),
                Instant.now()
        );
    }
}
