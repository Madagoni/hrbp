package com.example.Hr.Hrbp.Authentication.user;





import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

public enum Role {

    ORGANIZATION(
            Set.of(
                    Permission.ORGANIZATION_READ,
                    Permission.ORGANIZATION_UPDATE,
                    Permission.ORGANIZATION_CREATE,
                    Permission.ORGANIZATION_DELETE
            )
    ),
    MANAGERS(
            Set.of(
                    Permission.MANAGERS_READ,
                    Permission.MANAGERS_UPDATE,
                    Permission.MANAGERS_CREATE,
                    Permission.MANAGERS_DELETE,
                    Permission.ORGANIZATION_READ,
                    Permission.ORGANIZATION_UPDATE,
                    Permission.ORGANIZATION_CREATE,
                    Permission.ORGANIZATION_DELETE
            )
    ),

    EMPLOYEE(
            Set.of(
                    Permission.ORGANIZATION_READ,
                    Permission.ORGANIZATION_UPDATE,
                    Permission.ORGANIZATION_CREATE,
                    Permission.ORGANIZATION_DELETE,
                    Permission.EMPLOYEE_READ,
                    Permission.EMPLOYEE_UPDATE,
                    Permission.EMPLOYEE_DELETE,
                    Permission.EMPLOYEE_CREATE
            )
    );







    private final Set<Permission> permissions;

    Role(Set<Permission> permissions) {
        this.permissions = permissions;
    }

    public Set<Permission> getPermissions() {
        return permissions;
    }

    public List<SimpleGrantedAuthority> getAuthorities() {
        var authorities = getPermissions().stream()
                .map(permission -> new SimpleGrantedAuthority(permission.getPermission()))
                .collect(Collectors.toList());
        authorities.add(new SimpleGrantedAuthority("ROLE_" + this.name()));
        return authorities;
    }

}
