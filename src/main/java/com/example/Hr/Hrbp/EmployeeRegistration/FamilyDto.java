package com.example.Hr.Hrbp.EmployeeRegistration;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

public class FamilyDto {
	@Id	
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long empId;
	private String fatherName;
	private String motherName;
	public long getEmpId() {
		return empId;
	}
	public void setEmpId(long empId) {
		this.empId = empId;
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
	public FamilyDto(long empId, String fatherName, String motherName) {
		super();
		this.empId = empId;
		this.fatherName = fatherName;
		this.motherName = motherName;
	}
	public FamilyDto() {
		super();
	}
	
	

}