package com.example.Hr.Hrbp.LeaveRequest;

import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntity;
import com.example.Hr.Hrbp.Managers.Managers;
import com.example.Hr.Hrbp.Organisation.OrganisationEntity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
public class LeaveRequestEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long LrId;
    private String employeeId;
    private LocalDate startDate;
    private LocalDate endDate;
    private int noOfDays;
    private String leaveType;
    @Lob
    private String reason;
    @Column(columnDefinition = "LONGBLOB")
    private byte[] image;
    private String status;

    @ManyToOne()
    private EmployeeRegEntity employee;
    
    @ManyToOne()
    private OrganisationEntity organisation;
    
    @ManyToOne()
    private  Managers managers;

    // Getters and Setters
    public long getLrId() {
        return LrId;
    }
    public void setLrId(long lrId) {
        LrId = lrId;
    }

    public String getEmployeeId() {
        return employeeId;
    }
    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }
    public LocalDate getStartDate() {
        return startDate;
    }
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    public LocalDate getEndDate() {
        return endDate;
    }
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    public int getNoOfDays() {
        return noOfDays;
    }
    public void setNoOfDays(int noOfDays) {
        this.noOfDays = noOfDays;
    }
    public String getLeaveType() {
        return leaveType;
    }
    public void setLeaveType(String leaveType) {
        this.leaveType = leaveType;
    }
    public String getReason() {
        return reason;
    }
    public void setReason(String reason) {
        this.reason = reason;
    }
    public byte[] getImage() {
        return image;
    }
    public void setImage(byte[] image) {
        this.image = image;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public EmployeeRegEntity getEmployee() {
        return employee;
    }
    public void setEmployee(EmployeeRegEntity employee) {
        this.employee = employee;
    }
    

    public Managers getManagers() {
		return managers;
	}
	public void setManagers(Managers managers) {
		this.managers = managers;
	}
	public OrganisationEntity getOrganisation() {
		return organisation;
	}
	public void setOrganisation(OrganisationEntity organisation) {
		this.organisation = organisation;
	}
	public LeaveRequestEntity(long lrId, String employeeId, LocalDate startDate, LocalDate endDate, int noOfDays,
                              String leaveType, String reason, byte[] image, String status, EmployeeRegEntity employee) {
        super();
        LrId = lrId;
        this.employeeId = employeeId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.noOfDays = noOfDays;
        this.leaveType = leaveType;
        this.reason = reason;
        this.image = image;
        this.status = status;
        this.employee = employee;
    }

    public LeaveRequestEntity() {
        super();
    }
}
