package com.readverse.domain.enums;

/**
 * Tracks the types of actions performed within the system
 * Used for audit trails and activity monitoring
 */
public enum ActivityType {
    PUBLICATION_CREATED,
    PUBLICATION_UPDATED,
    PUBLICATION_DELETED,
    CRITIQUE_POSTED,
    CRITIQUE_MODIFIED,
    CRITIQUE_REMOVED,
    MEMBER_REGISTERED,
    MEMBER_LOGIN,
    MEMBER_LOGOUT,
    PERMISSION_CHANGED,
    CATEGORY_ASSIGNED,
    CONTENT_FLAGGED
}
