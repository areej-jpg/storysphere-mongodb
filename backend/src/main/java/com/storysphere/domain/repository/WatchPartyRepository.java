package com.storysphere.domain.repository;

import com.storysphere.domain.model.WatchParty;
import com.storysphere.domain.model.WatchPartyMessage;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface WatchPartyRepository {

    List<WatchParty> findUpcoming(Instant now);

    Optional<WatchParty> findById(Long partyId);

    WatchParty create(String movieTitle, String description, Instant startsAt, Long hostUserId, String hostName);

    void addAttendee(Long partyId, Long userId);

    void removeAttendee(Long partyId, Long userId);

    WatchPartyMessage addMessage(Long partyId, Long userId, String body);

    void delete(Long partyId);
}
