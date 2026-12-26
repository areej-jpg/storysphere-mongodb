package com.storysphere.presentation.controller;

import com.storysphere.application.service.WatchPartyService;
import com.storysphere.domain.exception.InvalidCredentialsException;
import com.storysphere.domain.model.User;
import com.storysphere.domain.model.WatchParty;
import com.storysphere.domain.model.WatchPartyAttendee;
import com.storysphere.domain.model.WatchPartyMessage;
import com.storysphere.presentation.dto.CreateWatchPartyRequest;
import com.storysphere.presentation.dto.WatchPartyAttendeeResponse;
import com.storysphere.presentation.dto.WatchPartyMessageRequest;
import com.storysphere.presentation.dto.WatchPartyMessageResponse;
import com.storysphere.presentation.dto.WatchPartyResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/watch-parties")
public class WatchPartyController {

    private final WatchPartyService watchPartyService;

    public WatchPartyController(WatchPartyService watchPartyService) {
        this.watchPartyService = watchPartyService;
    }

    @GetMapping
    public ResponseEntity<List<WatchPartyResponse>> list(@AuthenticationPrincipal User user) {
        Long viewerId = user == null ? null : user.getId();
        return ResponseEntity.ok(watchPartyService.listUpcoming().stream()
                .map(party -> toResponse(party, viewerId)).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<WatchPartyResponse> get(
            @PathVariable Long id,
            @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(toResponse(watchPartyService.get(id), user == null ? null : user.getId()));
    }

    @PostMapping
    public ResponseEntity<WatchPartyResponse> create(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CreateWatchPartyRequest request
    ) {
        User current = requireUser(user);
        WatchParty created = watchPartyService.create(
                request.movieTitle(),
                request.description(),
                request.startsAt(),
                current.getId(),
                current.getDisplayName() == null || current.getDisplayName().isBlank()
                        ? current.getUsername() : current.getDisplayName()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created, current.getId()));
    }

    @PostMapping("/{id}/attendees")
    public ResponseEntity<WatchPartyResponse> join(
            @PathVariable Long id,
            @AuthenticationPrincipal User user
    ) {
        User current = requireUser(user);
        return ResponseEntity.ok(toResponse(watchPartyService.join(id, current.getId()), current.getId()));
    }

    @DeleteMapping("/{id}/attendees/me")
    public ResponseEntity<WatchPartyResponse> leave(
            @PathVariable Long id,
            @AuthenticationPrincipal User user
    ) {
        User current = requireUser(user);
        return ResponseEntity.ok(toResponse(watchPartyService.leave(id, current.getId()), current.getId()));
    }

    @PostMapping("/{id}/messages")
    public ResponseEntity<WatchPartyMessageResponse> addMessage(
            @PathVariable Long id,
            @AuthenticationPrincipal User user,
            @Valid @RequestBody WatchPartyMessageRequest request
    ) {
        User current = requireUser(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toMessage(watchPartyService.addMessage(id, current.getId(), request.body())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal User user
    ) {
        watchPartyService.delete(id, requireUser(user).getId());
        return ResponseEntity.noContent().build();
    }

    private static User requireUser(User user) {
        if (user == null || user.getId() == null) {
            throw InvalidCredentialsException.invalidLogin();
        }
        return user;
    }

    private static WatchPartyResponse toResponse(WatchParty party, Long viewerId) {
        boolean attending = viewerId != null && party.attendees().stream()
                .anyMatch(attendee -> attendee.userId().equals(viewerId));
        return new WatchPartyResponse(
                party.id(),
                party.movieTitle(),
                party.description(),
                party.startsAt(),
                party.hostUserId(),
                party.hostName(),
                viewerId != null && party.hostUserId().equals(viewerId),
                attending,
                party.attendees().stream().map(WatchPartyController::toAttendee).toList(),
                attending ? party.messages().stream().map(WatchPartyController::toMessage).toList() : List.of(),
                party.createdAt()
        );
    }

    private static WatchPartyAttendeeResponse toAttendee(WatchPartyAttendee attendee) {
        return new WatchPartyAttendeeResponse(attendee.userId(), attendee.displayName());
    }

    private static WatchPartyMessageResponse toMessage(WatchPartyMessage message) {
        return new WatchPartyMessageResponse(
                message.id(), message.userId(), message.authorName(), message.body(), message.createdAt()
        );
    }
}
