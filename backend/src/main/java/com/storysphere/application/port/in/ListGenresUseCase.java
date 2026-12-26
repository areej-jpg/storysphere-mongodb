package com.storysphere.application.port.in;

import com.storysphere.domain.model.GenreLabel;

import java.util.List;

public interface ListGenresUseCase {

    List<GenreLabel> list();
}
