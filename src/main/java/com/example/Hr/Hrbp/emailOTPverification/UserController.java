package com.example.Hr.Hrbp.emailOTPverification;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class UserController {
	
	@Autowired
	private UserService userService;
		
	
	@PostMapping("/user-verify")
	public User verifyUser(@RequestParam String emailId,@RequestParam String password){
		
		User res =userService.verifyUser(emailId, password);
		return res;
	}
	
	
	 @DeleteMapping("/delete-users-by-employee-id/{employeeId}")
	    public void deleteUsersByEmployeeId(@PathVariable String employeeId) {
	        userService.deleteUsersByEmployeeId(employeeId);
	    }

}