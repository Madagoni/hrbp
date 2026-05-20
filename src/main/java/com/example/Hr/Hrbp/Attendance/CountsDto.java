package com.example.Hr.Hrbp.Attendance;

public class CountsDto {

    private long present;
    private long absent;
    private long holiday;
    private long total;
    
    
    public long getHoliday() {
		return holiday;
	}
    
	public void setHoliday(long holiday) {
		this.holiday = holiday;
	}

	public long getTotal() {
		return total;
	}
	public void setTotal(long total) {
		this.total = total;
	}
	public long getPresent() {
        return present;
    }
    public void setPresent(long present) {
        this.present = present;
    }
    public long getAbsent() {
        return absent;
    }
    public void setAbsent(long absent) {
        this.absent = absent;
    }
    public CountsDto() {
        super();
    }
	
}
