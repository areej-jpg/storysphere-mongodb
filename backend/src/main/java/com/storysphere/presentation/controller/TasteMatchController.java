package com.storysphere.presentation.controller;

import com.storysphere.application.port.in.GetTasteMatchUseCase;
import com.storysphere.domain.exception.InvalidCredentialsException;
import com.storysphere.domain.model.GenreRef;
import com.storysphere.domain.model.TasteMatch;
import com.storysphere.domain.model.TasteMatchWork;
import com.storysphere.domain.model.User;
import com.storysphere.presentation.dto.GenreResponse;
import com.storysphere.presentation.dto.TasteMatchResponse;
import com.storysphere.presentation.dto.TasteMatchWorkResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class TasteMatchController {

    private final GetTasteMatchUseCase getTasteMatchUseCase;

    public TasteMatchController(GetTasteMatchUseCase getTasteMatchUseCase) {
        this.getTasteMatchUseCase = getTasteMatchUseCase;
    }

    @GetMapping("/{userId}/taste-match")
    public ResponseEntity<TasteMatchResponse> compare(
            @PathVariable Long userId,
            @AuthenticationPrincipal User viewer
    ) {
        if (viewer == null || viewer.getId() == null) throw InvalidCredentialsException.invalidLogin();
        TasteMatch match = getTasteMatchUseCase.compare(viewer.getId(), userId);
        return ResponseEntity.ok(new TasteMatchResponse(
                match.userId(),
                match.displayName(),
                match.matchPercent(),
                match.yourRatedCount(),
                match.theirRatedCount(),
                match.sharedWorks().stream().map(TasteMatchController::toWork).toList(),
                match.sharedGenres().stream().map(TasteMatchController::toGenre).toList()
        ));
    }

    private static TasteMatchWorkResponse toWork(TasteMatchWork work) {
        return new TasteMatchWorkResponse(work.id(), work.kind(), work.title(), work.imageUrl(),
                work.year(), work.yourScore(), work.theirScore());
    }

    private static GenreResponse toGenre(GenreRef genre) {
        return new GenreResponse(genre.id(), genre.name());
    }
}
