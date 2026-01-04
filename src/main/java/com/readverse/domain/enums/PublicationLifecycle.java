package com.readverse.domain.enums;

/**
 * Represents the lifecycle status of a publication
 * Provides granular control over publication visibility and availability
 */
public enum PublicationLifecycle {
    DRAFT("Under development, not visible to readers"),
    PENDING_REVIEW("Awaiting moderation approval"),
    PUBLISHED("Publicly accessible and active"),
    ARCHIVED("No longer actively promoted"),
    DISCONTINUED("Removed from active catalog"),
    UNDER_REVISION("Temporarily unavailable for updates");
    
    private final String statusDescription;
    
    PublicationLifecycle(String statusDescription) {
        this.statusDescription = statusDescription;
    }
    
    public String getStatusDescription() {
        return statusDescription;
    }
    
    public boolean isAccessibleToReaders() {
        return this == PUBLISHED || this == ARCHIVED;
    }
}
