package com.example.Hr.Hrbp.Attendance;

import java.time.LocalTime;

import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntity;
import com.example.Hr.Hrbp.Managers.Managers;
import com.example.Hr.Hrbp.Organisation.OrganisationEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "attendance")
public class Attendance {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private String date;
	private String employeeId;
	private String firstName;
	private String lastName;
	private long empId;
	private String checkIn;
	private String checkOut;
	private long numberOfHours;
	@Column(columnDefinition = "LONGBLOB")
	private byte[] checkInPic;
	@Column(columnDefinition = "LONGBLOB")
	private byte[] checkOutPic;
	private double inLatitude;
	private double inLongitude;
	private double outLatitude;
	private double outLongitude;
	private String checkinLocation;
	private String checkoutLocation;
	private String status;
	private String workStatus;
	private String adminPunchReason;

	@ManyToOne
	@JsonIgnore
	private EmployeeRegEntity employee;

	@ManyToOne()
	private OrganisationEntity organisation;

	@ManyToOne()
	private Managers managers;

	public Managers getManagers() {
		return managers;
	}

	public void setManagers(Managers managers) {
		this.managers = managers;
	}

	public String getEmployeeId() {
		return employeeId;
	}

	public void setEmployeeId(String employeeId) {
		this.employeeId = employeeId;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getCheckIn() {
		return checkIn;
	}

	public void setCheckIn(String checkIn) {
		this.checkIn = checkIn;
	}

	public String getCheckOut() {
		return checkOut;
	}

	public void setCheckOut(String checkOut) {
		this.checkOut = checkOut;
	}

	public long getNumberOfHours() {
		return numberOfHours;
	}

	public void setNumberOfHours(long numberOfHours) {
		this.numberOfHours = numberOfHours;
	}

	public byte[] getCheckInPic() {
		return checkInPic;
	}

	public void setCheckInPic(byte[] checkInPic) {
		this.checkInPic = checkInPic;
	}

	public byte[] getCheckOutPic() {
		return checkOutPic;
	}

	public void setCheckOutPic(byte[] checkOutPic) {
		this.checkOutPic = checkOutPic;
	}

	public double getInLatitude() {
		return inLatitude;
	}

	public void setInLatitude(double inLatitude) {
		this.inLatitude = inLatitude;
	}

	public double getInLongitude() {
		return inLongitude;
	}

	public void setInLongitude(double inLongitude) {
		this.inLongitude = inLongitude;
	}

	public double getOutLatitude() {
		return outLatitude;
	}

	public void setOutLatitude(double outLatitude) {
		this.outLatitude = outLatitude;
	}

	public double getOutLongitude() {
		return outLongitude;
	}

	public void setOutLongitude(double outLongitude) {
		this.outLongitude = outLongitude;
	}

	public String getCheckinLocation() {
		return checkinLocation;
	}

	public void setCheckinLocation(String checkinLocation) {
		this.checkinLocation = checkinLocation;
	}

	public String getCheckoutLocation() {
		return checkoutLocation;
	}

	public void setCheckoutLocation(String checkoutLocation) {
		this.checkoutLocation = checkoutLocation;
	}

	public EmployeeRegEntity getEmployee() {
		return employee;
	}

	public void setEmployee(EmployeeRegEntity employee) {
		this.employee = employee;
	}

	public Attendance() {
		super();
	}

	public long getEmpId() {
		return empId;
	}

	public void setEmpId(long empId) {
		this.empId = empId;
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

	public OrganisationEntity getOrganisation() {
		return organisation;
	}

	public void setOrganisation(OrganisationEntity organisation) {
		this.organisation = organisation;
	}

	public String getWorkStatus() {
		return workStatus;
	}

	public void setWorkStatus(String workStatus) {
		this.workStatus = workStatus;
	}

	public String getAdminPunchReason() {
		return adminPunchReason;
	}

	public void setAdminPunchReason(String adminPunchReason) {
		this.adminPunchReason = adminPunchReason;
	}

	public Attendance(long id, String date, String employeeId, String firstName, String lastName, long empId,
			String checkIn, String checkOut, long numberOfHours, byte[] checkInPic, byte[] checkOutPic,
			double inLatitude, double inLongitude, double outLatitude, double outLongitude, String checkinLocation,
			String checkoutLocation, EmployeeRegEntity employee) {
		super();
		this.id = id;
		this.date = date;
		this.employeeId = employeeId;
		this.firstName = firstName;
		this.lastName = lastName;
		this.empId = empId;
		this.checkIn = checkIn;
		this.checkOut = checkOut;
		this.numberOfHours = numberOfHours;
		this.checkInPic = checkInPic;
		this.checkOutPic = checkOutPic;
		this.inLatitude = inLatitude;
		this.inLongitude = inLongitude;
		this.outLatitude = outLatitude;
		this.outLongitude = outLongitude;
		this.checkinLocation = checkinLocation;
		this.checkoutLocation = checkoutLocation;
		this.employee = employee;
	}

}
