package com.storysphere.domain.model;

/**
 * Marker base for domain entities.
 * Replace with concrete StorySphere entities as features are added.
 */
public abstract class DomainEntity {

    private final String id;

    protected DomainEntity(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }
}
