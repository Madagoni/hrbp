package com.example.Hr.Hrbp.Config;

public class ApplicationConfigBankDetailsDto {
	
	
	private int id;
	private String accountNo;
	private String ifsc;
	private String branch;
	private String bankName;
	private String companyName;
	
	
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getAccountNo() {
		return accountNo;
	}
	public void setAccountNo(String accountNo) {
		this.accountNo = accountNo;
	}
	public String getIfsc() {
		return ifsc;
	}
	public void setIfsc(String ifsc) {
		this.ifsc = ifsc;
	}
	public String getBranch() {
		return branch;
	}
	public void setBranch(String branch) {
		this.branch = branch;
	}
	public String getBankName() {
		return bankName;
	}
	public void setBankName(String bankName) {
		this.bankName = bankName;
	}
	public String getCompanyName() {
		return companyName;
	}
	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}
	
	
	public ApplicationConfigBankDetailsDto(int id, String accountNo, String ifsc, String branch, String bankName,
			String companyName) {
		super();
		this.id = id;
		this.accountNo = accountNo;
		this.ifsc = ifsc;
		this.branch = branch;
		this.bankName = bankName;
		this.companyName = companyName;
	}
	 
	public ApplicationConfigBankDetailsDto() {
		super();
	}
	

}
