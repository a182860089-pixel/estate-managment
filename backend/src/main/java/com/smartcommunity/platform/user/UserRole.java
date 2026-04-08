package com.smartcommunity.platform.user;

public enum UserRole {
    ADMIN,
    STAFF,
    OWNER;

    public String toAuthority() {
        return "ROLE_" + name();
    }
}

