package com.example.Hr.Hrbp.Authentication.auditing;


import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntity;
import com.example.Hr.Hrbp.Organisation.OrganisationEntity;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

public class ApplicationAuditAware implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (authentication == null || 
                !authentication.isAuthenticated() || 
                authentication instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof OrganisationEntity) {
            OrganisationEntity organization = (OrganisationEntity) principal;
            return Optional.ofNullable(String.valueOf(organization.getOrgId()));  // Convert Long to String
        }
        if (principal instanceof EmployeeRegEntity) {
            EmployeeRegEntity organization = (EmployeeRegEntity) principal;
            return Optional.ofNullable(String.valueOf(organization.getEmpId()));  // Convert Long to String
        }

        return Optional.empty();
    }
}
