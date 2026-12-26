package com.storysphere.application.service;

import com.storysphere.domain.exception.BusinessRuleViolationException;
import com.storysphere.domain.exception.ResourceNotFoundException;
import com.storysphere.domain.model.WatchParty;
import com.storysphere.domain.model.WatchPartyMessage;
import com.storysphere.domain.repository.WatchPartyRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class WatchPartyService {

    private final WatchPartyRepository watchPartyRepository;

    public WatchPartyService(WatchPartyRepository watchPartyRepository) {
        this.watchPartyRepository = watchPartyRepository;
    }

    public List<WatchParty> listUpcoming() {
        return watchPartyRepository.findUpcoming(Instant.now());
    }

    public WatchParty get(Long partyId) {
        return requireParty(partyId);
    }

    public WatchParty create(String movieTitle, String description, Instant startsAt, Long hostUserId, String hostName) {
        if (movieTitle == null || movieTitle.isBlank()) {
            throw new BusinessRuleViolationException("Movie title is required");
        }
        if (startsAt == null || !startsAt.isAfter(Instant.now())) {
            throw new BusinessRuleViolationException("Watch parties must be scheduled in the future");
        }
        return watchPartyRepository.create(movieTitle.trim(), blankToNull(description), startsAt, hostUserId, hostName);
    }

    public WatchParty join(Long partyId, Long userId) {
        WatchParty party = requireUpcomingParty(partyId);
        if (!party.attendees().stream().anyMatch(attendee -> attendee.userId().equals(userId))) {
            watchPartyRepository.addAttendee(partyId, userId);
        }
        return requireParty(partyId);
    }

    public WatchParty leave(Long partyId, Long userId) {
        WatchParty party = requireUpcomingParty(partyId);
        if (party.hostUserId().equals(userId)) {
            throw new BusinessRuleViolationException("The host cannot leave their own watch party");
        }
        watchPartyRepository.removeAttendee(partyId, userId);
        return requireParty(partyId);
    }

    public WatchPartyMessage addMessage(Long partyId, Long userId, String body) {
        WatchParty party = requireParty(partyId);
        boolean attending = party.attendees().stream().anyMatch(attendee -> attendee.userId().equals(userId));
        if (!attending) {
            throw new BusinessRuleViolationException("Join the watch party before posting a message");
        }
        if (body == null || body.isBlank()) {
            throw new BusinessRuleViolationException("Message body is required");
        }
        return watchPartyRepository.addMessage(partyId, userId, body.trim());
    }

    public void delete(Long partyId, Long userId) {
        WatchParty party = requireParty(partyId);
        if (!party.hostUserId().equals(userId)) {
            throw new BusinessRuleViolationException("Only the host can cancel this watch party");
        }
        watchPartyRepository.delete(partyId);
    }

    private WatchParty requireUpcomingParty(Long partyId) {
        WatchParty party = requireParty(partyId);
        if (!party.startsAt().isAfter(Instant.now())) {
            throw new BusinessRuleViolationException("This watch party has already started");
        }
        return party;
    }

    private WatchParty requireParty(Long partyId) {
        return watchPartyRepository.findById(partyId)
                .orElseThrow(() -> new ResourceNotFoundException("Watch party not found: " + partyId));
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) return null;
        return value.trim();
    }
}
