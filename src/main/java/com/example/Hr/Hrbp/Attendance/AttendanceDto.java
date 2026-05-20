package com.example.Hr.Hrbp.Attendance;

import jakarta.persistence.Column;

public class AttendanceDto {
	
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
	public String getAdminPunchReason() {
		return adminPunchReason;
	}
	public void setAdminPunchReason(String adminPunchReason) {
		this.adminPunchReason = adminPunchReason;
	}
	public String getWorkStatus() {
		return workStatus;
	}
	public void setWorkStatus(String workStatus) {
		this.workStatus = workStatus;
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
	public String getEmployeeId() {
		return employeeId;
	}
	public void setEmployeeId(String employeeId) {
		this.employeeId = employeeId;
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
	public long getEmpId() {
		return empId;
	}
	public void setEmpId(long empId) {
		this.empId = empId;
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
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	
	

}
