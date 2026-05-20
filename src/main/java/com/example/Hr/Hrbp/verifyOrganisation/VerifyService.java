package com.example.Hr.Hrbp.verifyOrganisation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.Hr.Hrbp.Organisation.OrganisationEntity;
import com.example.Hr.Hrbp.Organisation.OrganisationRepository;

@Service
public class VerifyService {
	
	@Autowired
	private VerifyRepo verifyRepo;
	@Autowired
	private OrganisationRepository organisationRepo;
	
	
	
	public VerifyDto verifyOrganisation(String companyEmailId, String password) throws OrganisationVerificationException {
		VerifyDto user = new VerifyDto();
	    
	    // Check if the company email ID exists in the database
	    OrganisationEntity org = organisationRepo.findByCompanyEmailId(companyEmailId).orElse(null);
	    
	    if (org == null) {
	        // Company email ID is incorrect
	        throw new OrganisationVerificationException("Error: Company email ID is incorrect.");
	    } else if (!org.getPassword().equals(password)) {
	        // Password is incorrect
	        throw new OrganisationVerificationException("Error: Incorrect password.");
	    } else {
	        // Both email ID and password are correct, proceed with login
	        user.setCompanyEmailId(companyEmailId);
	        user.setPassword(password);
	        user.setOrgId(org.getOrgId());
	        
	        System.out.println("User present");
	        
	        VerifyOrg verify=new VerifyOrg();
	        verify.setCompanyEmailId(companyEmailId);
	        verify.setOrganisation(org);
	        verify.setPassword(password);
	        VerifyOrg savedUser = verifyRepo.save(verify);
	        
	        if (savedUser == null) {
	            System.out.println("Error: User could not be saved.");
	            throw new OrganisationVerificationException("Error: User verification failed.");
	        }
	        
	        // Successful login
	        System.out.println("Login successful");
	        return user;
	    }
	}

   
   public void deleteOrgByCompanyEmailId(String companyEmailId) {
	   verifyRepo.deleteByCompanyEmailId(companyEmailId);
   }
	

}
