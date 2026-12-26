package com.storysphere.application.service;

import com.storysphere.application.port.in.ManageLibrariesUseCase;
import com.storysphere.domain.exception.BusinessRuleViolationException;
import com.storysphere.domain.exception.ResourceNotFoundException;
import com.storysphere.domain.model.LibrarySummary;
import com.storysphere.domain.repository.LibraryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LibraryService implements ManageLibrariesUseCase {

    private static final int MAX_NAME_LENGTH = 80;
    private static final int MAX_DESCRIPTION_LENGTH = 500;

    private final LibraryRepository libraryRepository;

    public LibraryService(LibraryRepository libraryRepository) {
        this.libraryRepository = libraryRepository;
    }

    @Override
    public List<LibrarySummary> listMine(Long userId) {
        return libraryRepository.findByOwner(userId);
    }

    @Override
    public LibrarySummary create(Long userId, String name, String description, boolean isPublic) {
        return libraryRepository.create(userId, requireName(name), cleanDescription(description), isPublic);
    }

    @Override
    public LibrarySummary update(Long userId, Long libraryId, String name, String description, boolean isPublic) {
        requireOwnedLibrary(userId, libraryId);
        return libraryRepository.update(userId, libraryId, requireName(name), cleanDescription(description), isPublic);
    }

    @Override
    public void delete(Long userId, Long libraryId) {
        requireOwnedLibrary(userId, libraryId);
        libraryRepository.delete(userId, libraryId);
    }

    @Override
    public LibrarySummary addWork(Long userId, Long libraryId, Long bookId, Long movieId) {
        requireOwnedLibrary(userId, libraryId);
        Target target = resolveTarget(bookId, movieId);
        boolean exists = target.bookId() != null
                ? libraryRepository.bookExists(target.bookId())
                : libraryRepository.movieExists(target.movieId());
        if (!exists) {
            throw new ResourceNotFoundException("Catalog work not found");
        }
        return libraryRepository.addWork(userId, libraryId, target.bookId(), target.movieId());
    }

    @Override
    public LibrarySummary removeWork(Long userId, Long libraryId, Long bookId, Long movieId) {
        requireOwnedLibrary(userId, libraryId);
        Target target = resolveTarget(bookId, movieId);
        return libraryRepository.removeWork(userId, libraryId, target.bookId(), target.movieId());
    }

    private void requireOwnedLibrary(Long userId, Long libraryId) {
        libraryRepository.findOwnedById(userId, libraryId)
                .orElseThrow(() -> new ResourceNotFoundException("Library", libraryId));
    }

    private static Target resolveTarget(Long bookId, Long movieId) {
        boolean hasBook = bookId != null;
        boolean hasMovie = movieId != null;
        if (hasBook == hasMovie) {
            throw new BusinessRuleViolationException("Provide exactly one of bookId or movieId");
        }
        return new Target(bookId, movieId);
    }

    private static String requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new BusinessRuleViolationException("Library name is required");
        }
        String trimmed = name.trim();
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new BusinessRuleViolationException("Library name must be 80 characters or fewer");
        }
        return trimmed;
    }

    private static String cleanDescription(String description) {
        if (description == null || description.isBlank()) {
            return null;
        }
        String trimmed = description.trim();
        if (trimmed.length() > MAX_DESCRIPTION_LENGTH) {
            throw new BusinessRuleViolationException("Description must be 500 characters or fewer");
        }
        return trimmed;
    }

    private record Target(Long bookId, Long movieId) {
    }
}
