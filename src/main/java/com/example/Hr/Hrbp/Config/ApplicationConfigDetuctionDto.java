package com.example.Hr.Hrbp.Config;

public class ApplicationConfigDetuctionDto {
	private int id;
	private String esi;
	private String pf;
	private String detuction;
	private String allowances;
	private String timings;
	private String address;
	private String contactNo;
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getEsi() {
		return esi;
	}
	public void setEsi(String esi) {
		this.esi = esi;
	}
	public String getPf() {
		return pf;
	}
	public void setPf(String pf) {
		this.pf = pf;
	}
	public String getDetuction() {
		return detuction;
	}
	public void setDetuction(String detuction) {
		this.detuction = detuction;
	}
	public String getAllowances() {
		return allowances;
	}
	public void setAllowances(String allowances) {
		this.allowances = allowances;
	}
	public String getTimings() {
		return timings;
	}
	public void setTimings(String timings) {
		this.timings = timings;
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	public String getContactNo() {
		return contactNo;
	}
	public void setContactNo(String contactNo) {
		this.contactNo = contactNo;
	}
	public ApplicationConfigDetuctionDto(int id, String esi, String pf, String detuction, String allowances,
			String timings, String address, String contactNo) {
		super();
		this.id = id;
		this.esi = esi;
		this.pf = pf;
		this.detuction = detuction;
		this.allowances = allowances;
		this.timings = timings;
		this.address = address;
		this.contactNo = contactNo;
	}
	public ApplicationConfigDetuctionDto() {
		super();
	}
	
	
	

}
