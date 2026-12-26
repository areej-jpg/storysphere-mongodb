package com.storysphere.application.service;

import com.storysphere.application.port.in.ListGenresUseCase;
import com.storysphere.domain.model.GenreLabel;
import com.storysphere.domain.repository.GenreRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GenreService implements ListGenresUseCase {

    private final GenreRepository genreRepository;

    public GenreService(GenreRepository genreRepository) {
        this.genreRepository = genreRepository;
    }

    @Override
    public List<GenreLabel> list() {
        return genreRepository.findAll();
    }
}
