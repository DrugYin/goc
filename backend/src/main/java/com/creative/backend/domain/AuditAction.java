package com.creative.backend.domain;

public final class AuditAction {

    private AuditAction() {}

    public static final String LOGIN = "LOGIN";
    public static final String REGISTER = "REGISTER";
    public static final String DELETE_USER = "DELETE_USER";
    public static final String UPDATE_USER_STATUS = "UPDATE_USER_STATUS";
    public static final String UPDATE_USER_ROLES = "UPDATE_USER_ROLES";
    public static final String RESET_USER_PASSWORD = "RESET_USER_PASSWORD";
    public static final String CHANGE_PASSWORD = "CHANGE_PASSWORD";
}
