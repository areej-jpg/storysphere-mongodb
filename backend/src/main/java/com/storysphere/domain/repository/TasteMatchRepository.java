package com.storysphere.domain.repository;

import com.storysphere.domain.model.TasteMatch;

public interface TasteMatchRepository {

    TasteMatch compare(Long viewerUserId, Long targetUserId);
}
