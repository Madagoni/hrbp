package com.example.Hr.Hrbp.EmployeeRegistration;

import com.example.Hr.Hrbp.Authentication.user.Role;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

public class EmployeeDTO {
	private long empId;

	// Basic Information
	private String prefix;
	private String firstName;
	private String lastName;
	private String employeeId;
	private String password;
	private String emailId;
	private String contactNumber1;
	private String gender;
	private String dateofBirth;
	private String bloodGroup;
	private String nationality;
	private String workEmail;
	private String joiningDate;
	private String hno;
	private String city;
	private String state;

	// Personal Details
	private String aadharNumber;
	private String panNumber;
	private String passportNo;
	private String maritalStatus;
	private String contactNumber2;
	private String uan;
	private String shift;
	private String shiftType;
	
	private double currentCtc;
	private String previousCompanyName;
	private String previousExperience;
	

	// Family Details
	private String fatherName;
	private String motherName;

	
	// Education Qualification
	private String higherQualification;
	
	private boolean verified;
	private String department;
	private String designation;
	
	private String bankAccount;
	private String bankName;


	//@Enumerated(EnumType.STRING)
	private Role role; 
	private String workStatus;
	

	private byte[] profilePic;
	


	
	public long getEmpId() {
		return empId;
	}
	
	


	public Role getRole() {
		return role;
	}




	public void setRole(Role role) {
		this.role = role;
	}
	
	




	public String getDepartment() {
		return department;
	}




	public void setDepartment(String department) {
		this.department = department;
	}

   


	public String getBankAccount() {
		return bankAccount;
	}




	public void setBankAccount(String bankAccount) {
		this.bankAccount = bankAccount;
	}




	public String getBankName() {
		return bankName;
	}




	public void setBankName(String bankName) {
		this.bankName = bankName;
	}




	public String getDesignation() {
		return designation;
	}




	public void setDesignation(String designation) {
		this.designation = designation;
	}




	public double getCurrentCtc() {
		return currentCtc;
	}




	public void setCurrentCtc(double currentCtc) {
		this.currentCtc = currentCtc;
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




	public String getShiftType() {
		return shiftType;
	}




	public void setShiftType(String shiftType) {
		this.shiftType = shiftType;
	}




	public boolean isVerified() {
		return verified;
	}




	public void setVerified(boolean verified) {
		this.verified = verified;
	}




	public void setEmpId(long empId) {
		this.empId = empId;
	}


	public String getPrefix() {
		return prefix;
	}


	public void setPrefix(String prefix) {
		this.prefix = prefix;
	}


	public String getFirstName() {
		return firstName;
	}


	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}


	public String getLastName() {
		return lastName;
	}


	public void setLastName(String lastName) {
		this.lastName = lastName;
	}


	public String getEmployeeId() {
		return employeeId;
	}


	public void setEmployeeId(String employeeId) {
		this.employeeId = employeeId;
	}


	public String getPassword() {
		return password;
	}


	public void setPassword(String password) {
		this.password = password;
	}


	public String getEmailId() {
		return emailId;
	}


	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}


	public String getContactNumber1() {
		return contactNumber1;
	}


	public void setContactNumber1(String contactNumber1) {
		this.contactNumber1 = contactNumber1;
	}


	public String getGender() {
		return gender;
	}


	public void setGender(String gender) {
		this.gender = gender;
	}


	public String getDateofBirth() {
		return dateofBirth;
	}


	public void setDateofBirth(String dateofBirth) {
		this.dateofBirth = dateofBirth;
	}


	public String getBloodGroup() {
		return bloodGroup;
	}


	public void setBloodGroup(String bloodGroup) {
		this.bloodGroup = bloodGroup;
	}


	public String getNationality() {
		return nationality;
	}


	public void setNationality(String nationality) {
		this.nationality = nationality;
	}


	public String getWorkEmail() {
		return workEmail;
	}


	public void setWorkEmail(String workEmail) {
		this.workEmail = workEmail;
	}


	public String getJoiningDate() {
		return joiningDate;
	}


	public void setJoiningDate(String joiningDate) {
		this.joiningDate = joiningDate;
	}


	public String getHno() {
		return hno;
	}


	public void setHno(String hno) {
		this.hno = hno;
	}


	public String getCity() {
		return city;
	}


	public void setCity(String city) {
		this.city = city;
	}


	public String getState() {
		return state;
	}


	public void setState(String state) {
		this.state = state;
	}


	public String getAadharNumber() {
		return aadharNumber;
	}


	public void setAadharNumber(String aadharNumber) {
		this.aadharNumber = aadharNumber;
	}


	public String getPanNumber() {
		return panNumber;
	}


	public void setPanNumber(String panNumber) {
		this.panNumber = panNumber;
	}


	public String getPassportNo() {
		return passportNo;
	}


	public void setPassportNo(String passportNo) {
		this.passportNo = passportNo;
	}


	public String getMaritalStatus() {
		return maritalStatus;
	}


	public void setMaritalStatus(String maritalStatus) {
		this.maritalStatus = maritalStatus;
	}


	public String getContactNumber2() {
		return contactNumber2;
	}


	public void setContactNumber2(String contactNumber2) {
		this.contactNumber2 = contactNumber2;
	}


	public String getUan() {
		return uan;
	}


	public void setUan(String uan) {
		this.uan = uan;
	}


	public String getShift() {
		return shift;
	}


	public void setShift(String shift) {
		this.shift = shift;
	}


	public String getFatherName() {
		return fatherName;
	}


	public void setFatherName(String fatherName) {
		this.fatherName = fatherName;
	}


	public String getMotherName() {
		return motherName;
	}


	public void setMotherName(String motherName) {
		this.motherName = motherName;
	}


	public String getHigherQualification() {
		return higherQualification;
	}


	public void setHigherQualification(String higherQualification) {
		this.higherQualification = higherQualification;
	}





	public String getWorkStatus() {
		return workStatus;
	}


	public void setWorkStatus(String workStatus) {
		this.workStatus = workStatus;
	}


	


	public byte[] getProfilePic() {
		return profilePic;
	}


	public void setProfilePic(byte[] profilePic) {
		this.profilePic = profilePic;
	}


	public EmployeeDTO() {
		super();
	}

	// Constructors, Getters, and Setters

}
