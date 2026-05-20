package com.example.Hr.Hrbp.EmployeeRegistration;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

public class PreviousExperienceDto {
	
	@Id	
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long empId;
	
	private String previousCompanyName;
	private String previousExperience;
	private String department;
	private String designation;
	private String currentCtc;
	public long getEmpId() {
		return empId;
	}
	public void setEmpId(long empId) {
		this.empId = empId;
	}
	public String getPreviousCompanyName() {
		return previousCompanyName;
	}
	public void setPreviousCompanyName(String previousCompanyName) {
		this.previousCompanyName = previousCompanyName;
	}
	public String getPreviousExperience() {
		return previousExperience;
	}
	public void setPreviousExperience(String previousExperience) {
		this.previousExperience = previousExperience;
	}
	public String getDepartment() {
		return department;
	}
	public void setDepartment(String department) {
		this.department = department;
	}
	public String getDesignation() {
		return designation;
	}
	public void setDesignation(String designation) {
		this.designation = designation;
	}
	public String getCurrentCtc() {
		return currentCtc;
	}
	public void setCurrentCtc(String previousCtc) {
		this.currentCtc = previousCtc;
	}
	public PreviousExperienceDto(long empId, String previousCompanyName, String previousExperience, String department,
			String designation, String currentCtc) {
		super();
		this.empId = empId;
		this.previousCompanyName = previousCompanyName;
		this.previousExperience = previousExperience;
		this.department = department;
		this.designation = designation;
		this.currentCtc = currentCtc;
	}
	public PreviousExperienceDto() {
		super();
	}
	

}