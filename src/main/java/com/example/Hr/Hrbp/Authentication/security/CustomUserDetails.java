package com.example.Hr.Hrbp.Authentication.security;


import com.example.Hr.Hrbp.Authentication.user.Role;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntity;
import com.example.Hr.Hrbp.Managers.Managers;
import com.example.Hr.Hrbp.Organisation.OrganisationEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;


public class CustomUserDetails implements UserDetails {

    private final String email;
    private String password;
    private final Role role;
    private final Object user;


    public CustomUserDetails(OrganisationEntity organization) {
        this.email = organization.getCompanyEmailId();
        this.password =organization.getPassword();
        this.role = organization.getRole();
        this.user = organization; // StoreDepartment the user object
    }
    public CustomUserDetails(EmployeeRegEntity employeeRegEntity) {
        this.email = employeeRegEntity.getEmailId();
        this.password =employeeRegEntity.getPassword();
        this.role = employeeRegEntity.getRole();
        this.user = employeeRegEntity; // StoreDepartment the user object
    }
    
    public CustomUserDetails(Managers manager) {
        this.email = manager.getEmailId();
        this.password =manager.getPassword();
        this.role = manager.getRole();
        this.user = manager; // StoreDepartment the user object
    }



    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return (Collection<? extends GrantedAuthority>) role.getAuthorities();
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    public Object getUser() {
        return user; // Return the stored user object
    }
}

