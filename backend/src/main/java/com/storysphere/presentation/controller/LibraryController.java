package com.storysphere.presentation.controller;

import com.storysphere.application.port.in.ManageLibrariesUseCase;
import com.storysphere.domain.exception.InvalidCredentialsException;
import com.storysphere.domain.model.LibraryItemPreview;
import com.storysphere.domain.model.LibrarySummary;
import com.storysphere.domain.model.User;
import com.storysphere.presentation.dto.AddLibraryItemRequest;
import com.storysphere.presentation.dto.CreateLibraryRequest;
import com.storysphere.presentation.dto.LibraryItemPreviewResponse;
import com.storysphere.presentation.dto.LibrarySummaryResponse;
import com.storysphere.presentation.dto.UpdateLibraryRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/libraries")
public class LibraryController {

    private final ManageLibrariesUseCase manageLibrariesUseCase;

    public LibraryController(ManageLibrariesUseCase manageLibrariesUseCase) {
        this.manageLibrariesUseCase = manageLibrariesUseCase;
    }

    @GetMapping
    public ResponseEntity<List<LibrarySummaryResponse>> list(@AuthenticationPrincipal User user) {
        User current = requireUser(user);
        return ResponseEntity.ok(manageLibrariesUseCase.listMine(current.getId()).stream()
                .map(LibraryController::toResponse).toList());
    }

    @PostMapping
    public ResponseEntity<LibrarySummaryResponse> create(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CreateLibraryRequest request
    ) {
        User current = requireUser(user);
        LibrarySummary created = manageLibrariesUseCase.create(current.getId(), request.name(),
                request.description(), request.isPublic());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LibrarySummaryResponse> update(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @Valid @RequestBody UpdateLibraryRequest request
    ) {
        User current = requireUser(user);
        return ResponseEntity.ok(toResponse(manageLibrariesUseCase.update(current.getId(), id,
                request.name(), request.description(), request.isPublic())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal User user, @PathVariable Long id) {
        manageLibrariesUseCase.delete(requireUser(user).getId(), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/items")
    public ResponseEntity<LibrarySummaryResponse> addItem(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestBody AddLibraryItemRequest request
    ) {
        User current = requireUser(user);
        return ResponseEntity.ok(toResponse(manageLibrariesUseCase.addWork(
                current.getId(), id, request.bookId(), request.movieId())));
    }

    @DeleteMapping("/{id}/items/{kind}/{workId}")
    public ResponseEntity<LibrarySummaryResponse> removeItem(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @PathVariable String kind,
            @PathVariable Long workId
    ) {
        User current = requireUser(user);
        Long bookId = "book".equalsIgnoreCase(kind) ? workId : null;
        Long movieId = "movie".equalsIgnoreCase(kind) ? workId : null;
        return ResponseEntity.ok(toResponse(manageLibrariesUseCase.removeWork(
                current.getId(), id, bookId, movieId)));
    }

    private static User requireUser(User user) {
        if (user == null || user.getId() == null) throw InvalidCredentialsException.invalidLogin();
        return user;
    }

    private static LibrarySummaryResponse toResponse(LibrarySummary library) {
        List<LibraryItemPreviewResponse> items = library.previewItems().stream()
                .map(LibraryController::toPreview).toList();
        return new LibrarySummaryResponse(library.id(), library.name(), library.description(),
                library.isPublic(), library.itemCount(), items);
    }

    private static LibraryItemPreviewResponse toPreview(LibraryItemPreview item) {
        return new LibraryItemPreviewResponse(item.workId(), item.kind(), item.title(), item.imageUrl());
    }
}
