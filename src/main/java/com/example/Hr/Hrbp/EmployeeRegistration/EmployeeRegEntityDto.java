package com.example.Hr.Hrbp.EmployeeRegistration;

import java.util.List;

public class EmployeeRegEntityDto {

    private long empId;
    private String firstName;
    private String lastName;
    private String employeeId;
    private String date; // If this is meant to represent a single date, you can clarify its purpose
    private String emailId;
    private String status;
    private String workStatus;

    
    private byte[] profilePic;

    // New field for absent dates
    private List<String> absentDates;

    // Getters and Setters
    public long getEmpId() {
        return empId;
    }

    public void setEmpId(long empId) {
        this.empId = empId;
    }

    public String getWorkStatus() {
		return workStatus;
	}

	public void setWorkStatus(String workStatus) {
		this.workStatus = workStatus;
	}

	public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getEmailId() {
        return emailId;
    }

    public void setEmailId(String emailId) {
        this.emailId = emailId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public byte[] getProfilePic() {
        return profilePic;
    }

    public void setProfilePic(byte[] profilePic) {
        this.profilePic = profilePic;
    }

    public List<String> getAbsentDates() {
        return absentDates;
    }

    public void setAbsentDates(List<String> absentDates) {
        this.absentDates = absentDates;
    }

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public EmployeeRegEntityDto() {
		super();
	}
	
    
}
