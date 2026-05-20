package com.example.Hr.Hrbp.emailOTPverification;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntity;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegRepository;
import com.example.Hr.Hrbp.Organisation.OrganisationEntity;
import com.example.Hr.Hrbp.Organisation.OrganisationRepository;

@Service
public class UserService {
	@Autowired
	private UserRepo userRepo;
	
	@Autowired
	private OrganisationRepository organisationRepo;
	
	
	@Autowired
	private EmployeeRegRepository employeeRepo;
	
	
	
	
	public User verifyUser(String emailId, String password) {
	    // Retrieve the employee by email ID
	    EmployeeRegEntity employee = employeeRepo.findByEmailId(emailId).orElse(null);
	    
	    // Check if the email ID exists in the database
	    if (employee == null) {
	        // Email ID is incorrect
	        throw new RuntimeException("Error: Incorrect Email ID.");
	    }
	    
	    // Check if the password matches the one stored in the database
	    if (!employee.getPassword().equals(password)) {
	        // Password is incorrect
	        throw new RuntimeException("Error: Incorrect password.");
	    }
	    
	    // Both email ID and password are correct, proceed with verification
	    User user = new User();
	    user.setEmailId(emailId);
	    user.setPassword(password);
	    user.setVerified(true);  // Set the user as verified
	    user.setEmployee(employee);
	    user.setEmployeeId(employee.getEmployeeId());
	    
	    System.out.println("User present, login successful.");
	    
	    // Save the verified user
	    User savedUser = userRepo.save(user);
	    
	    if (savedUser == null) {
	        throw new RuntimeException("Error: User verification failed.");
	    }
	    
	    // Return the saved user (indicating a successful login)
	    return savedUser;
	}
	
	public void deleteUsersByEmployeeId(String employeeId) {
        userRepo.deleteByEmployeeId(employeeId);
    }
}