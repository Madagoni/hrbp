package com.example.Hr.Hrbp.EmployeeRegistration;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

public class PersonalDto {
	@Id	
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long empId;
	
	private String aadharNumber;
	private String panNumber;
	private String passportNo;
	private String maritalStatus;
	private String contactNumber2;
	private String uan;
	
	public long getEmpId() {
		return empId;
	}
	public void setEmpId(long empId) {
		this.empId = empId;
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
	
	public PersonalDto(long empId, String aadharNumber, String panNumber, String passportNo, String maritalStatus,
			String contactNumber2, String uan) {
		super();
		this.empId = empId;
		this.aadharNumber = aadharNumber;
		this.panNumber = panNumber;
		this.passportNo = passportNo;
		this.maritalStatus = maritalStatus;
		this.contactNumber2 = contactNumber2;
		this.uan = uan;
	}
	public PersonalDto() {
		super();
	}
	
	

}