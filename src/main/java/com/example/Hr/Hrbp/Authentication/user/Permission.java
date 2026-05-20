package com.example.Hr.Hrbp.Authentication.user;

public enum Permission {

    ORGANIZATION_READ("organization:read"),
    ORGANIZATION_UPDATE("organization:update"),
    ORGANIZATION_CREATE("organization:create"),
    ORGANIZATION_DELETE("organization:delete"),


    EMPLOYEE_READ("employee:read"),
    EMPLOYEE_UPDATE("employee:update"),
    EMPLOYEE_DELETE("employee:delete"),
    EMPLOYEE_CREATE("employee:create"),
	
	MANAGERS_READ("manager:read"),
    MANAGERS_UPDATE("manager:update"),
    MANAGERS_DELETE("manager:delete"),
    MANAGERS_CREATE("manager:create");











    private final String permission;

    // Constructor
    Permission(String permission) {
        this.permission = permission;
    }

    // Getter
    public String getPermission() {
        return permission;
    }
}
