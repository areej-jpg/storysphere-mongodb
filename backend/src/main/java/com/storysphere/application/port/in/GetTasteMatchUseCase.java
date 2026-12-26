package com.storysphere.application.port.in;

import com.storysphere.domain.model.TasteMatch;

public interface GetTasteMatchUseCase {

    TasteMatch compare(Long viewerUserId, Long targetUserId);
}
