package com.example.Hr.Hrbp.Config;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="application_config")
public class ApplicationConfiguration {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int appId;
	private byte[] logo;
	private byte[] header;
	private byte[] footer;
	private String accountNo;
	private String ifsc;
	private String branch;
	private String bankName;
	private String companyName;
	private String esi;
	private String pf;
	private String deduction;
	private String allowances;
	private String timings;
	private String address;
	private String contactNum;
	private String termsConditions;
	private String ruleSet;
	private String greetingNotification;
	public int getAppId() {
		return appId;
	}
	public void setAppId(int appId) {
		this.appId = appId;
	}
	public byte[] getLogo() {
		return logo;
	}
	public void setLogo(byte[] logo) {
		this.logo = logo;
	}
	public byte[] getHeader() {
		return header;
	}
	public void setHeader(byte[] header) {
		this.header = header;
	}
	public byte[] getFooter() {
		return footer;
	}
	public void setFooter(byte[] footer) {
		this.footer = footer;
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
	public String getDeduction() {
		return deduction;
	}
	public void setDeduction(String deduction) {
		this.deduction = deduction;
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
	public String getContactNum() {
		return contactNum;
	}
	public void setContactNum(String contactNum) {
		this.contactNum = contactNum;
	}
	public String getTermsConditions() {
		return termsConditions;
	}
	public void setTermsConditions(String termsConditions) {
		this.termsConditions = termsConditions;
	}
	public String getRuleSet() {
		return ruleSet;
	}
	public void setRuleSet(String ruleSet) {
		this.ruleSet = ruleSet;
	}
	public String getGreetingNotification() {
		return greetingNotification;
	}
	public void setGreetingNotification(String greetingNotification) {
		this.greetingNotification = greetingNotification;
	}
	public ApplicationConfiguration(int appId, byte[] logo, byte[] header, byte[] footer, String accountNo, String ifsc,
			String branch, String bankName, String companyName, String esi, String pf, String deduction,
			String allowances, String timings, String address, String contactNum, String termsConditions,
			String ruleSet, String greetingNotification) {
		super();
		this.appId = appId;
		this.logo = logo;
		this.header = header;
		this.footer = footer;
		this.accountNo = accountNo;
		this.ifsc = ifsc;
		this.branch = branch;
		this.bankName = bankName;
		this.companyName = companyName;
		this.esi = esi;
		this.pf = pf;
		this.deduction = deduction;
		this.allowances = allowances;
		this.timings = timings;
		this.address = address;
		this.contactNum = contactNum;
		this.termsConditions = termsConditions;
		this.ruleSet = ruleSet;
		this.greetingNotification = greetingNotification;
	}
	public ApplicationConfiguration() {
		super();
	}
	
	
	
	
	
	

}
