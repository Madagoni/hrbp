package com.example.Hr.Hrbp.Authentication.security;



import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntity;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegRepository;
import com.example.Hr.Hrbp.Managers.ManagerRepo;
import com.example.Hr.Hrbp.Managers.Managers;
import com.example.Hr.Hrbp.Organisation.OrganisationEntity;
import com.example.Hr.Hrbp.Organisation.OrganisationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private OrganisationRepository organisationRepository;
    
	@Autowired
	private ManagerRepo managersRepo;

    @Autowired
    private EmployeeRegRepository employeeRegRepository;

    public CustomUserDetailsService(OrganisationRepository organisationRepository, EmployeeRegRepository employeeRegRepository) {
        this.organisationRepository = organisationRepository;
        this.employeeRegRepository = employeeRegRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        System.out.println("Email being searched: " + email);

        Optional<OrganisationEntity> orgOpt = organisationRepository.findByCompanyEmailId(email);
        if (orgOpt.isPresent()) {
            System.out.println("Organisation user found: " + orgOpt.get());
            return new CustomUserDetails(orgOpt.get());
        }

        Optional<EmployeeRegEntity> empOpt = employeeRegRepository.findByEmailId(email);
        System.out.println("empOpt"+empOpt);
        if (empOpt.isPresent()) {
            System.out.println("Employee user found: " + empOpt.get());
            return new CustomUserDetails(empOpt.get());
        }
        
        Optional<Managers> managers = managersRepo.findByEmailId(email);
        System.out.println("manager"+managers);
        if (managers.isPresent()) {
            System.out.println("managers user found: " + managers.get());
            return new CustomUserDetails(managers.get());
        }


        throw new UsernameNotFoundException("User not found with email: " + email);
    }


}
