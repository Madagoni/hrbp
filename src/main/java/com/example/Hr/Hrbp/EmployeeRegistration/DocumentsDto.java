package com.example.Hr.Hrbp.EmployeeRegistration;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

public class DocumentsDto {
	@Id	
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long empId;
	
    private byte[] profilePic;
	
	private byte[] document1;

	
	public long getEmpId() {
		return empId;
	}

	public void setEmpId(long empId) {
		this.empId = empId;
	}

	public byte[] getProfilePic() {
		return profilePic;
	}

	public void setProfilePic(byte[] profilePic) {
		this.profilePic = profilePic;
	}

	public byte[] getDocument1() {
		return document1;
	}

	public void setDocument1(byte[] document1) {
		this.document1 = document1;
	}


	public DocumentsDto(long empId, byte[] profilePic, byte[] document1) {
		super();
		this.empId = empId;
		this.profilePic = profilePic;
		this.document1 = document1;

	}

	public DocumentsDto() {
		super();
	}
	
	
	

}