package com.example.Hr.Hrbp.Config;

public class ApplicationConfigRulesDto {
	private int id;
	private String termsConditions;
	private String ruleSet;
	private String greetingNotification;
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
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
	public ApplicationConfigRulesDto(int id, String termsConditions, String ruleSet, String greetingNotification) {
		super();
		this.id = id;
		this.termsConditions = termsConditions;
		this.ruleSet = ruleSet;
		this.greetingNotification = greetingNotification;
	}
	public ApplicationConfigRulesDto() {
		super();
	}
	

}
