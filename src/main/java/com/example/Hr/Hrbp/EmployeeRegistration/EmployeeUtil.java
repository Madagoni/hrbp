package com.example.Hr.Hrbp.EmployeeRegistration;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EmployeeUtil {
	
	@Autowired
	private EmployeeRegRepository empRepo;
	private static final int PASSWORD_Length = 8;
	
	// A simple in-memory store for employee passwords; in a real application, use a database
    private Map<String, String> employeePasswords = new HashMap<>();
	
	public String generateRandomPassword() {
		String chars= "ABCDEFGHIJKLMNOPQRSTUVXYZabcdefghijklmnopqrstuvwxyz1234567890";
		Random random = new Random();
		StringBuilder sb = new StringBuilder(PASSWORD_Length);
		for (int i=0; i<PASSWORD_Length; i++) {
			sb.append(chars.charAt(random.nextInt(chars.length())));
		}
		return sb.toString();
	}
	
	
	
	public String generateEmployeeId(String companyPrefix, long count) {
	    // Ensure count is within the range to avoid format issues
	    int employeeNumber = (int) (count % 1000); 
	    return String.format("%s-%03d", companyPrefix, employeeNumber);
	}
	
	  //////////// payslip id generation   ///////
	  public String generatePaySlipId(long count) {
			// Ensure count is within the range to avoid format issues
	        int payslipNumber = (int) (count % 1000); // Taking modulo 1000 to ensure it fits in "ABC-000" format
			return String.format("MAP-%03d",payslipNumber);
		}
	  
	
	// * Stores the password for a given employee ID.
    // * In a real application, this should store the password securely in a database.
	public void storePassword(String employeeId,String password) {
		employeePasswords.put(employeeId,password);
		
	}
	
	//Verifies if the provided old password matches the stored password for the given employee ID.
	public boolean verifyOldPassword(String employeeId, String oldPassword) {
		
		  EmployeeRegEntity emp=empRepo.findByEmployeeId(employeeId).orElse(null);
			
			return oldPassword.equals(emp.getPassword());		
		}
	
}