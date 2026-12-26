package com.storysphere.application.service;

import com.storysphere.application.port.in.GetTasteMatchUseCase;
import com.storysphere.domain.exception.BusinessRuleViolationException;
import com.storysphere.domain.exception.ResourceNotFoundException;
import com.storysphere.domain.model.TasteMatch;
import com.storysphere.domain.repository.ProfileRepository;
import com.storysphere.domain.repository.TasteMatchRepository;
import org.springframework.stereotype.Service;

@Service
public class TasteMatchService implements GetTasteMatchUseCase {

    private final ProfileRepository profileRepository;
    private final TasteMatchRepository tasteMatchRepository;

    public TasteMatchService(ProfileRepository profileRepository, TasteMatchRepository tasteMatchRepository) {
        this.profileRepository = profileRepository;
        this.tasteMatchRepository = tasteMatchRepository;
    }

    @Override
    public TasteMatch compare(Long viewerUserId, Long targetUserId) {
        if (viewerUserId.equals(targetUserId)) {
            throw new BusinessRuleViolationException("You cannot compare your taste with yourself");
        }
        profileRepository.findIdentity(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", targetUserId));
        return tasteMatchRepository.compare(viewerUserId, targetUserId);
    }
}
