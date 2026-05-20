package com.example.Hr.Hrbp.Organisation;
 
import java.io.IOException;
import java.util.List;
import java.util.Optional;

import com.example.Hr.Hrbp.Authentication.auth.AuthenticationResponse;
import com.example.Hr.Hrbp.Authentication.auth.AuthenticationService;
import com.example.Hr.Hrbp.Authentication.userUtil.UserUtilService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.Hr.Hrbp.EmployeeRegistration.DuplicateRecordException;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeUtil;
import com.example.Hr.Hrbp.emailOTPverification.EmailService;

import jakarta.mail.MessagingException;
import jakarta.persistence.EntityNotFoundException;
 
@Service
public class OrganisationService {
	@Autowired
	public OrganisationRepository organisationRepo;
	@Autowired
	public EmployeeUtil employeeUtil;
	
	@Autowired
	public EmailService emailservice;

	@Autowired
	private UserUtilService userUtilService;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private AuthenticationService authenticationService;

	public AuthenticationResponse saveOrganisation(OrganisationEntity organisation) throws MessagingException {

		if (organisationRepo.existsByCompanyEmailId(organisation.getCompanyEmailId()) ) {
			throw new DuplicateRecordException("Email ID already exists");
		}
		if (organisationRepo.existsByPrimaryContact(organisation.getPrimaryContact() )) {
			throw new DuplicateRecordException("ContactNumber ID already exists");
		}
		if(organisationRepo.existsByCompanyName(organisation.getCompanyName())) {
			throw new DuplicateRecordException("companyName already exists");
		}
		// Generate random password and employee ID
		String generatedPassword = employeeUtil.generateRandomPassword();
		String encodedPassword = passwordEncoder.encode(generatedPassword);
		// String generatedEmployeeId = employeeUtil.generateEmployeeId(organisationRepo.count() + 1);
		organisation.setPassword(encodedPassword);
		organisation.setOrganizationId(userUtilService.generateUserRoleId(organisation.getRole()));

		String emailTo = organisation.getCompanyEmailId();
		String companyName=organisation.getCompanyName();
		String subject = "Greetings from " ;
		// Send email with company and organization name included
		emailservice.sendEmailOrganisation(emailTo, subject, generatedPassword, companyName, subject);
		System.out.println("generatedPassword  : "+generatedPassword);
		organisationRepo.save(organisation);
		// Generate JWT response
		return authenticationService.generateJwtResponse(organisation);

	}
 
 
	///////////////////Get By Id//////////////////////////////////////////
	public Optional<OrganisationEntity> getByOrganisationId(long OrgId){
		Optional<OrganisationEntity> organisation = organisationRepo.findById(OrgId);
		return organisation;
	}
	
	/////////////////////////Get ALL/////////////////////////

	public List<OrganisationEntity> getAllOrganisations(){
		List<OrganisationEntity> All =organisationRepo.findAll();
		return All;
	}
	
////////////Partially Update ///////////////////////////////////////////////
public OrganisationEntity partialUpdate(long OrgId,OrganisationEntity updateOrg) {
	OrganisationEntity update = organisationRepo.findById(OrgId) .orElseThrow();
	
	//Optional.ofNullable(dto.getPrefix()).ifPresent(employee::setPrefix);
	Optional.ofNullable(updateOrg.getCompanyName()).ifPresent(update::setCompanyName);
	Optional.ofNullable(updateOrg.getCompanyEmailId()).ifPresent(update::setCompanyEmailId);
	Optional.ofNullable(updateOrg.getCompanyAddress()).ifPresent(update::setCompanyAddress);
	Optional.ofNullable(updateOrg.getBusinessType()).ifPresent(update::setBusinessType);
	Optional.ofNullable(updateOrg.getCity()).ifPresent(update::setCity);
	Optional.ofNullable(updateOrg.getGstIn()).ifPresent(update::setGstIn);
	Optional.ofNullable(updateOrg.getState()).ifPresent(update::setState);
	Optional.ofNullable(updateOrg.getPincode()).ifPresent(update::setPincode);
	Optional.ofNullable(updateOrg.getPrimaryContact()).ifPresent(update::setPrimaryContact);
	Optional.ofNullable(updateOrg.getSecondaryContact()).ifPresent(update::setSecondaryContact);
	return organisationRepo.save(update);
}

 //////////////////////////////////Update//////////////////////////////

public OrganisationEntity updateOrganisationDetails(long orgId, MultipartFile companyLogo,
        MultipartFile companyStamp) throws IOException {
    
    Optional<OrganisationEntity> optionalOrganisation = organisationRepo.findById(orgId);
    if (!optionalOrganisation.isPresent()) {
        throw new IllegalArgumentException("Organisation not found with id: " + orgId);
    }

    OrganisationEntity organisation = optionalOrganisation.get();

    if (companyLogo != null && !companyLogo.isEmpty()) {
        organisation.setCompanyLogo(companyLogo.getBytes());
    }

    if (companyStamp != null && !companyStamp.isEmpty()) {
        organisation.setCompanyStamp(companyStamp.getBytes());
    }
    
    return organisationRepo.save(organisation);
}
 

	public void  deleteByOrganisationId(long OrgId) {
		organisationRepo.deleteById(OrgId);
	}

	public void clearAllOrganisationCache() {
		// This method will clear the cache for all organisations
	}
	
	// Changes the password of an employee after verifying the old password
	public boolean changeOrganisationPassword(String companyEmailId, String oldPassword, String newPassword) {
	    // Verify the old password only if the organization exists
	    OrganisationEntity optionalOrg = organisationRepo.findByCompanyEmailId(companyEmailId).orElse(null);

	    if (optionalOrg == null) {
	        // Handle the case where the companyEmailId is not found
	        throw new EntityNotFoundException("Organisation with email ID " + companyEmailId + " not found.");
	    }

	    // Verify the old password
	    if (verifyOldPassword(companyEmailId, oldPassword)) {
	        // Update the password and save the entity
	        optionalOrg.setPassword(newPassword); 
	        organisationRepo.save(optionalOrg); 
	        return true; // Password updated successfully
	    }

	    // If old password verification fails
	    return false; 
	}

  //Verifies if the provided old password matches the stored password for the given employee ID.
  	public boolean verifyOldPassword(String companyEmailId, String oldPassword) {
  		OrganisationEntity optionalOrg = organisationRepo.findByCompanyEmailId(companyEmailId).orElse(null); // Assuming the repository method is findByEmployeeId(String employeeId)
        
  			
  			return oldPassword.equals(optionalOrg.getPassword());		
  		}
    
	
}