package com.example.Hr.Hrbp.EmployeeRegistration;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

public class BasicDto {
	@Id	
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long empId;
	//Basic
	
	private String contactNumber1;
	private String hno;
	private String city;
	private String state;
	public long getEmpId() {
		return empId;
	}
	public void setEmpId(long empId) {
		this.empId = empId;
	}
	public String getContactNumber1() {
		return contactNumber1;
	}
	public void setContactNumber1(String contactNumber1) {
		this.contactNumber1 = contactNumber1;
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
	public BasicDto(long empId, String contactNumber1, String hno, String city, String state) {
		super();
		this.empId = empId;
		this.contactNumber1 = contactNumber1;
		this.hno = hno;
		this.city = city;
		this.state = state;
	}
	public BasicDto() {
		super();
	}
	
	

}