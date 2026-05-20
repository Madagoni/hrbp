package com.example.Hr.Hrbp.EmployeeRegistration;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

public class HighestQualificationDto {
	@Id	
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long empId;
	private String higherQualification;
	
	public long getEmpId() {
		return empId;
	}
	public void setEmpId(long empId) {
		this.empId = empId;
	}
	public String getHigherQualification() {
		return higherQualification;
	}
	public void setHigherQualification(String higherQualification) {
		this.higherQualification = higherQualification;
	}
	public HighestQualificationDto(long empId, String higherQualification) {
		super();
		this.empId = empId;
		this.higherQualification = higherQualification;
	}
	public HighestQualificationDto() {
		super();
	}
	

}