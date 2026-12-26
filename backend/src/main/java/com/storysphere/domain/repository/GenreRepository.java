package com.storysphere.domain.repository;

import com.storysphere.domain.model.GenreLabel;

import java.util.List;

public interface GenreRepository {

    List<GenreLabel> findAll();
}
