package com.storysphere.domain.repository;

import com.storysphere.domain.model.LibrarySummary;

import java.util.List;
import java.util.Optional;

public interface LibraryRepository {

    List<LibrarySummary> findByOwner(Long ownerId);

    Optional<LibrarySummary> findOwnedById(Long ownerId, Long libraryId);

    LibrarySummary create(Long ownerId, String name, String description, boolean isPublic);

    LibrarySummary update(Long ownerId, Long libraryId, String name, String description, boolean isPublic);

    void delete(Long ownerId, Long libraryId);

    LibrarySummary addWork(Long ownerId, Long libraryId, Long bookId, Long movieId);

    LibrarySummary removeWork(Long ownerId, Long libraryId, Long bookId, Long movieId);

    boolean bookExists(Long bookId);

    boolean movieExists(Long movieId);
}
