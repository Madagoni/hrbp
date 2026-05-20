package com.example.Hr.Hrbp.emailOTPverification;

import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="user_table")
public class User {
	
	
	@Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long user_id;
	private String employeeId;
	private String emailId;
	private String password;
	private boolean verified;
	
	
	@ManyToOne()
	private EmployeeRegEntity employee;


	public Long getUser_id() {
		return user_id;
	}


	public void setUser_id(Long user_id) {
		this.user_id = user_id;
	}


	public String getEmployeeId() {
		return employeeId;
	}


	public void setEmployeeId(String employeeId) {
		this.employeeId = employeeId;
	}


	public String getEmailId() {
		return emailId;
	}


	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}


	public String getPassword() {
		return password;
	}


	public void setPassword(String password) {
		this.password = password;
	}


	public boolean isVerified() {
		return verified;
	}


	public void setVerified(boolean verified) {
		this.verified = verified;
	}


	public EmployeeRegEntity getEmployee() {
		return employee;
	}


	public void setEmployee(EmployeeRegEntity employee) {
		this.employee = employee;
	}


	public User(Long user_id, String employeeId, String emailId, String password, boolean verified,
			EmployeeRegEntity employee) {
		super();
		this.user_id = user_id;
		this.employeeId = employeeId;
		this.emailId = emailId;
		this.password = password;
		this.verified = verified;
		this.employee = employee;
	}


	public User() {
		super();
	}
	
	
	

}