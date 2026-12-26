package com.storysphere.application.port.in;

import com.storysphere.domain.model.LibrarySummary;

import java.util.List;

public interface ManageLibrariesUseCase {

    List<LibrarySummary> listMine(Long userId);

    LibrarySummary create(Long userId, String name, String description, boolean isPublic);

    LibrarySummary update(Long userId, Long libraryId, String name, String description, boolean isPublic);

    void delete(Long userId, Long libraryId);

    LibrarySummary addWork(Long userId, Long libraryId, Long bookId, Long movieId);

    LibrarySummary removeWork(Long userId, Long libraryId, Long bookId, Long movieId);
}
