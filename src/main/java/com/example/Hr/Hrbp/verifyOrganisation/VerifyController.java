package com.example.Hr.Hrbp.verifyOrganisation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value="api/verify")
public class VerifyController {
	
	@Autowired
	private VerifyService verifyService;
	
	 @PostMapping("/org-verify")
	    public ResponseEntity<?> verifyUser(@RequestParam String companyEmailId, @RequestParam String password) {
	        try {
	            VerifyDto res = verifyService.verifyOrganisation(companyEmailId, password);
	            return new ResponseEntity<>(res, HttpStatus.OK); // Return 200 OK for successful login
	        } catch (OrganisationVerificationException ex) {
	            // Return a JSON response with 401 Unauthorized
	            ApiResponse apiResponse = new ApiResponse(ex.getMessage(), HttpStatus.UNAUTHORIZED.value());
	            return new ResponseEntity<>(apiResponse, HttpStatus.UNAUTHORIZED);
	        }
	    }

	
	 @DeleteMapping("/delete-org-by-id/{companyEmailId}")
	    public void deleteOrgByEmailId(@PathVariable String companyEmailId) {
		 verifyService.deleteOrgByCompanyEmailId(companyEmailId);
	    }

}
