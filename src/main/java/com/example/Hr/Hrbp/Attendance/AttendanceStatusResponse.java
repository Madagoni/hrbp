package com.example.Hr.Hrbp.Attendance;

public class AttendanceStatusResponse {
	
    private String status;
    private long checkOutId;
    private String date;

    public AttendanceStatusResponse() {
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setCheckOutId(long checkOutId) {
        this.checkOutId = checkOutId;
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

    public long getCheckOutId() {
        return checkOutId;
    }

}
