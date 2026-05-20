package com.example.Hr.Hrbp.Authentication.auth;


import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.Hr.Hrbp.Authentication.config.JwtService;
import com.example.Hr.Hrbp.Authentication.security.CustomUserDetails;
import com.example.Hr.Hrbp.Authentication.security.CustomUserDetailsService;
import com.example.Hr.Hrbp.Authentication.token.Token;
import com.example.Hr.Hrbp.Authentication.token.TokenRepository;
import com.example.Hr.Hrbp.Authentication.token.TokenType;
import com.example.Hr.Hrbp.Authentication.userUtil.UserUtilService;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntity;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegRepository;
import com.example.Hr.Hrbp.Managers.ManagerRepo;
import com.example.Hr.Hrbp.Managers.Managers;
import com.example.Hr.Hrbp.Organisation.OrganisationEntity;
import com.example.Hr.Hrbp.Organisation.OrganisationRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


@Service
public class AuthenticationService {


    @Autowired
    private TokenRepository tokenRepository;
    @Autowired
    private OrganisationRepository organisationRepository; // Add this
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private CustomUserDetailsService customUserDetailsService;
    @Autowired
    private UserUtilService userUtilService;
    @Autowired
    private EmployeeRegRepository employeeRegRepository;
    
	@Autowired
	private ManagerRepo managersRepo;

    public AuthenticationService(TokenRepository tokenRepository, OrganisationRepository organisationRepository, PasswordEncoder passwordEncoder, JwtService jwtService, AuthenticationManager authenticationManager, CustomUserDetailsService customUserDetailsService, UserUtilService userUtilService) {
        this.tokenRepository = tokenRepository;
        this.organisationRepository = organisationRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.customUserDetailsService = customUserDetailsService;
        this.userUtilService = userUtilService;
    }

///////////////////  Generate JWT Response  ///////////////////////////

    public AuthenticationResponse generateJwtResponse(Object user) {
        UserDetails userDetails;
        Map<String, Object> extraClaims = new HashMap<>(); // Create a map for extra claims


        if (user instanceof OrganisationEntity) {
            OrganisationEntity org = (OrganisationEntity) user;
            userDetails = new CustomUserDetails(org);
            // Add claims specific to Organization
            extraClaims.put("oId",org.getOrgId());
            extraClaims.put("companyName", org.getCompanyName());
            extraClaims.put("email", org.getCompanyEmailId());
            extraClaims.put("role", org.getRole().name());
            extraClaims.put("organizationId",org.getOrganizationId());

        }
        else if (user instanceof Managers) {
        	Managers manager = (Managers) user;
            userDetails = new CustomUserDetails(manager);

            // Add claims specfic to EmployeeRegEntity
            extraClaims.put("empId",manager.getmId());
            extraClaims.put("firstName", manager.getFirstName());
            extraClaims.put("email", manager.getEmailId());
            extraClaims.put("role", manager.getRole().name());
            extraClaims.put("employeeId",manager.getEmployeeId());
            extraClaims.put("orgId", manager.getOrganisation().getOrgId());

        }

        else if (user instanceof EmployeeRegEntity) {
            EmployeeRegEntity emp = (EmployeeRegEntity) user;
            userDetails = new CustomUserDetails(emp);

            // Add claims specfic to EmployeeRegEntity
            extraClaims.put("empId",emp.getEmpId());
            extraClaims.put("firstName", emp.getFirstName());
            extraClaims.put("email", emp.getEmailId());
            extraClaims.put("role", emp.getRole().name());
            extraClaims.put("employeeId",emp.getEmployeeId());
            extraClaims.put("orgId", emp.getOrganisation().getOrgId());

        }

        else {
            throw new IllegalArgumentException("Invalid user type");
        }

        // Set the subject claim to the user's email
        extraClaims.put("email", userDetails.getUsername()); // This sets the sub to the email
        // Generate the JWT token with the extra claims
        String jwtToken = jwtService.generateToken(extraClaims, userDetails);
        String refreshToken = jwtService.generateRefreshToken(extraClaims,userDetails);
        saveUserToken(user, jwtToken);
        return new AuthenticationResponse(jwtToken, refreshToken);
    }




    /////////////////// (Login)  Authenticate  Method /////////////////////////


//    public AuthenticationResponse authenticate(String email, String password) {
//        // Authenticate user
//        try {
//            // Authenticate user
//            authenticationManager.authenticate(
//                    new UsernamePasswordAuthenticationToken(email, password)
//            );
//        } catch (UsernameNotFoundException e) {
//            throw new IllegalArgumentException("Email does not exist");
//        } catch (BadCredentialsException e) {
//            throw new IllegalArgumentException("Invalid password");
//        }
//
//
//        System.out.println("1");
//
//        // Load user details
//        UserDetails userDetails = customUserDetailsService.loadUserByUsername(email);
//        System.out.println(userDetails);
//        Object user = ((CustomUserDetails) userDetails).getUser(); // Assuming you can retrieve the user object
//
//        // Create extra claims map
//        Map<String, Object> extraClaims = new HashMap<>();
//
//        System.out.println("3");
//        // Populate extra claims based on user type
//
//        if (user instanceof OrganisationEntity) {
//            OrganisationEntity org = (OrganisationEntity) user;
//            extraClaims.put("orgId", org.getOrgId());
//            extraClaims.put("companyName", org.getCompanyName());
//            extraClaims.put("email", org.getCompanyEmailId());
//            extraClaims.put("role", org.getRole().name());
//            extraClaims.put("organizationId", org.getOrganizationId());
//            System.out.println("organisation :");
//
//        }
//        else if (user instanceof Managers) {
//        	Managers emp = (Managers) user;
//            userDetails = new CustomUserDetails(emp);
//            System.out.println("Employeee :");
//
//            // Add claims specific to AdmissionAndFee
//            extraClaims.put("mId",emp.getmId());
//            extraClaims.put("firstName", emp.getFirstName());
//            extraClaims.put("lastName", emp.getLastName());
//            extraClaims.put("email", emp.getEmailId());
//            extraClaims.put("role", emp.getRole());
//            extraClaims.put("employeeId",emp.getEmployeeId());
//            extraClaims.put("orgId", emp.getOrganisation().getOrgId());
//
//        }
//        else if (user instanceof EmployeeRegEntity) {
//            EmployeeRegEntity emp = (EmployeeRegEntity) user;
//            userDetails = new CustomUserDetails(emp);
//            System.out.println("Employeee :");
//
//            // Add claims specific to AdmissionAndFee
//            extraClaims.put("empId",emp.getEmpId());
//            extraClaims.put("firstName", emp.getFirstName());
//            extraClaims.put("lastName", emp.getLastName());
//            extraClaims.put("email", emp.getEmpId());
//            extraClaims.put("role", emp.getRole());
//            extraClaims.put("employeeId",emp.getEmployeeId());
//            extraClaims.put("orgId", emp.getOrganisation().getOrgId());
//
//        }
//
//        else {
//            System.out.println("none :");
//
//            throw new IllegalArgumentException("Invalid user type");
//        }
//
//        // Set the subject claim to the user's email
//        extraClaims.put("email", userDetails.getUsername()); // This sets the sub to the email
//        System.out.println("entered :");
//        // Generate JWT token with extra claims
//        String jwtToken = jwtService.generateToken(extraClaims, userDetails);
//        String refreshToken = jwtService.generateRefreshToken(extraClaims, userDetails);
//        System.out.println("token generated :");
//        // Revoke existing user tokens and save the new token
//        revokeAllUserTokens(userDetails);
//        saveUserToken(userDetails, jwtToken);
//
//        // Return response with tokens and extra claims
//        return new AuthenticationResponse(jwtToken, refreshToken); // Modify your AuthenticationResponse to accept extra claims
//    }

    public AuthenticationResponse authenticate(String email, String password) {
        // 1. Try OrganisationEntity
        Optional<OrganisationEntity> orgOpt = organisationRepository.findByCompanyEmailId(email);
        if (orgOpt.isPresent()) {
            OrganisationEntity org = orgOpt.get();
            if (passwordEncoder.matches(password, org.getPassword())) {
                return createAuthResponseForOrg(org);
            }
        }

        // 2. Try Managers
        Optional<Managers> manOpt = managersRepo.findByEmailId(email);
        if (manOpt.isPresent()) {
            Managers man = manOpt.get();
            if (passwordEncoder.matches(password, man.getPassword())) {
                return createAuthResponseForManager(man);
            }
        }

        // 3. Try EmployeeRegEntity
        Optional<EmployeeRegEntity> empOpt = employeeRegRepository.findByEmailId(email);
        if (empOpt.isPresent()) {
            EmployeeRegEntity emp = empOpt.get();
            if (passwordEncoder.matches(password, emp.getPassword())) {
                return createAuthResponseForEmployee(emp);
            }
        }

        throw new IllegalArgumentException("Invalid email or password");
    }

    private AuthenticationResponse createAuthResponseForOrg(OrganisationEntity org) {
        UserDetails userDetails = new CustomUserDetails(org);

        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("orgId", org.getOrgId());
        extraClaims.put("companyName", org.getCompanyName());
        extraClaims.put("email", org.getCompanyEmailId());
        extraClaims.put("role", org.getRole().name());
        extraClaims.put("organizationId", org.getOrganizationId());

        String jwtToken = jwtService.generateToken(extraClaims, userDetails);
        String refreshToken = jwtService.generateRefreshToken(extraClaims, userDetails);

        revokeAllUserTokens(userDetails);
        saveUserToken(userDetails, jwtToken);

        return new AuthenticationResponse(jwtToken, refreshToken);
    }

    private AuthenticationResponse createAuthResponseForManager(Managers manager) {
        UserDetails userDetails = new CustomUserDetails(manager);

        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("mId", manager.getmId());
        extraClaims.put("firstName", manager.getFirstName());
        extraClaims.put("lastName", manager.getLastName());
        extraClaims.put("email", manager.getEmailId());
        extraClaims.put("role", manager.getRole());
        extraClaims.put("employeeId", manager.getEmployeeId());
        if (manager.getOrganisation() != null)
            extraClaims.put("orgId", manager.getOrganisation().getOrgId());

        String jwtToken = jwtService.generateToken(extraClaims, userDetails);
        String refreshToken = jwtService.generateRefreshToken(extraClaims, userDetails);

        revokeAllUserTokens(userDetails);
        saveUserToken(userDetails, jwtToken);

        return new AuthenticationResponse(jwtToken, refreshToken);
    }

    private AuthenticationResponse createAuthResponseForEmployee(EmployeeRegEntity emp) {
        UserDetails userDetails = new CustomUserDetails(emp);

        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("empId", emp.getEmpId());
        extraClaims.put("firstName", emp.getFirstName());
        extraClaims.put("lastName", emp.getLastName());
        extraClaims.put("email", emp.getEmailId());
        extraClaims.put("role", emp.getRole());
        extraClaims.put("employeeId", emp.getEmployeeId());
        if (emp.getOrganisation() != null)
            extraClaims.put("orgId", emp.getOrganisation().getOrgId());

        String jwtToken = jwtService.generateToken(extraClaims, userDetails);
        String refreshToken = jwtService.generateRefreshToken(extraClaims, userDetails);

        revokeAllUserTokens(userDetails);
        saveUserToken(userDetails, jwtToken);

        return new AuthenticationResponse(jwtToken, refreshToken);
    }


//////////////////////////   Save User Token  //////////////////////////////

    private void saveUserToken(Object user, String jwtToken) {
        Token token = new Token();
        token.setToken(jwtToken);
        token.setTokenType(TokenType.BEARER);
        token.setExpired(false);
        token.setRevoked(false);
        if (user instanceof CustomUserDetails) {
            token.setUser(((CustomUserDetails) user).getUser());
        }
        tokenRepository.save(token);
    }


////////////////////////    Revoke All User Tokens //////////////////////////

    private void revokeAllUserTokens(UserDetails userDetails) {
        List<Token> validUserTokens = tokenRepository.findAllValidTokensByUser(getUserId(userDetails));
        if (validUserTokens.isEmpty()) return;

        validUserTokens.forEach(token -> {
            token.setExpired(true);
            token.setRevoked(true);
        });
        tokenRepository.saveAll(validUserTokens);
    }



    //////////////////////     Refresh Token ///////////////////

    public void refreshToken(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // Extract refresh token from request header
        final String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Refresh token is missing or malformed");
        }

        final String refreshToken = authHeader.substring(7);
        String email = jwtService.extractUsername(refreshToken); // Assuming the refresh token contains the username

        if (email != null) {
            UserDetails userDetails = customUserDetailsService.loadUserByUsername(email);
            Object user = ((CustomUserDetails) userDetails).getUser(); // Retrieve user object

            // Validate the refresh token
            if (jwtService.isTokenValid(refreshToken, userDetails)) {
                // Create extra claims map
                Map<String, Object> extraClaims = new HashMap<>();

                if (user instanceof OrganisationEntity) {
                    OrganisationEntity org = (OrganisationEntity) user;
                    extraClaims.put("oId", org.getOrgId());
                    extraClaims.put("companyName", org.getCompanyName());
                    extraClaims.put("email", org.getCompanyEmailId());
                    extraClaims.put("role", org.getRole().name());
                    extraClaims.put("organizationId", org.getOrganizationId());
                    System.out.println("organisation :");

                }
                else if (user instanceof Managers) {
                	Managers emp = (Managers) user;
                    userDetails = new CustomUserDetails(emp);
                    System.out.println("Employeee :");

                    // Add claims specific to AdmissionAndFee
                    extraClaims.put("empId",emp.getmId());
                    extraClaims.put("firstName", emp.getFirstName());
                    extraClaims.put("email", emp.getEmailId());
                    extraClaims.put("role", emp.getRole());
                    extraClaims.put("employeeId",emp.getEmployeeId());
                    extraClaims.put("orgId", emp.getOrganisation().getOrgId());

                }
                else if (user instanceof EmployeeRegEntity) {
                    EmployeeRegEntity emp = (EmployeeRegEntity) user;
                    userDetails = new CustomUserDetails(emp);
                    System.out.println("Employeee :");

                    // Add claims specific to AdmissionAndFee
                    extraClaims.put("empId",emp.getEmpId());
                    extraClaims.put("firstName", emp.getFirstName());
                    extraClaims.put("email", emp.getEmpId());
                    extraClaims.put("role", emp.getRole());
                    extraClaims.put("employeeId",emp.getEmployeeId());
                    extraClaims.put("orgId", emp.getOrganisation().getOrgId());

                }

                else {
                    System.out.println("none :");

                    throw new IllegalArgumentException("Invalid user type");
                }

                // Set the subject claim to the user's email
                extraClaims.put("email", userDetails.getUsername()); // This sets the sub to the email

                // Generate new access token with extra claims
                String newAccessToken = jwtService.generateToken(extraClaims, userDetails);
                String newRefreshToken = jwtService.generateRefreshToken(extraClaims, userDetails);

                // Revoke all previous tokens and save the new tokens
                revokeAllUserTokens(userDetails);
                saveUserToken(userDetails, newAccessToken);

                // Send the new tokens back to the client in the response
                AuthenticationResponse authResponse = new AuthenticationResponse(newAccessToken, newRefreshToken);
                response.setContentType("application/json");
                new ObjectMapper().writeValue(response.getOutputStream(), authResponse);
            } else {
                throw new IllegalArgumentException("Invalid refresh token");
            }
        }
    }


///////////////////////    getUserId //////////////////

    private Integer getUserId(UserDetails userDetails) {
        String email = userDetails.getUsername();
        // Use the repositories to get the user ID based on email
        if (organisationRepository.findByCompanyEmailId(email).isPresent()) {
            return Math.toIntExact(organisationRepository.findByCompanyEmailId(email).get().getOrgId());
        }
        if (employeeRegRepository.findByEmailId(email).isPresent()) {
            return Math.toIntExact(employeeRegRepository.findByEmailId(email).get().getEmpId());
        }
        
        if (managersRepo.findByEmailId(email).isPresent()) {
            return Math.toIntExact(managersRepo.findByEmailId(email).get().getmId());
        }
        throw new IllegalArgumentException("User not found");
    }



}
