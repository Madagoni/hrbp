package com.example.Hr.Hrbp.EmployeeRegistration;

public class BankDto {
	
	private String bankName;
	private String  bankAccount;
	private String ifscCode;
	private String bankBranch;
	
	public String getBankName() {
		return bankName;
	}
	public void setBankName(String bankName) {
		this.bankName = bankName;
	}
	public String getBankAccount() {
		return bankAccount;
	}
	public void setBankAccount(String bankAccount) {
		this.bankAccount = bankAccount;
	}
	public String getIfscCode() {
		return ifscCode;
	}
	public void setIfscCode(String ifscCode) {
		this.ifscCode = ifscCode;
	}
	public String getBankBranch() {
		return bankBranch;
	}
	public void setBankBranch(String bankBranch) {
		this.bankBranch = bankBranch;
	}
	
	public BankDto(String bankName, String bankAccount, String ifscCode, String bankBranch) {
		super();
		this.bankName = bankName;
		this.bankAccount = bankAccount;
		this.ifscCode = ifscCode;
		this.bankBranch = bankBranch;
	}
	
	public BankDto() {
		super();
		
	}
	
	

}
