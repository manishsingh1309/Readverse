package com.readverse.domain.enums;

/**
 * Defines the role and permission levels for platform members
 * Implements a hierarchical access control system
 */
public enum MembershipTier {
    READER("Standard member with read and critique privileges"),
    AUTHOR("Can publish content and manage own publications"),
    EDITOR("Moderate content and assist authors"),
    ADMINISTRATOR("Full system access and configuration control");
    
    private final String tierDescription;
    
    MembershipTier(String tierDescription) {
        this.tierDescription = tierDescription;
    }
    
    public String getTierDescription() {
        return tierDescription;
    }
    
    public boolean canPublishContent() {
        return this == AUTHOR || this == EDITOR || this == ADMINISTRATOR;
    }
    
    public boolean canModerate() {
        return this == EDITOR || this == ADMINISTRATOR;
    }
}
