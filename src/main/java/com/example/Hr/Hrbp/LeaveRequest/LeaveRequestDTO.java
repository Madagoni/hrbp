package com.example.Hr.Hrbp.LeaveRequest;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;

public class LeaveRequestDTO {
	
	    private long lrId;
	    private String employeeId;
	    
	    @JsonFormat(pattern = "yyyy-MM-dd")
	    private LocalDate startDate;
	    @JsonFormat(pattern = "yyyy-MM-dd")
	    private LocalDate endDate;
	    private int noOfDays;
	    private String leaveType;
	    private String reason;
	    private String status;
		public long getLrId() {
			return lrId;
		}
		public void setLrId(long lrId) {
			this.lrId = lrId;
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
		public String getStatus() {
			return status;
		}
		public void setStatus(String status) {
			this.status = status;
		}
		public LeaveRequestDTO(long lrId, String employeeId, LocalDate startDate, LocalDate endDate, int noOfDays,
				String leaveType, String reason, String status) {
			super();
			this.lrId = lrId;
			this.employeeId = employeeId;
			this.startDate = startDate;
			this.endDate = endDate;
			this.noOfDays = noOfDays;
			this.leaveType = leaveType;
			this.reason = reason;
			this.status = status;
		}
		public LeaveRequestDTO() {
			super();
		}
	    
	    

}
