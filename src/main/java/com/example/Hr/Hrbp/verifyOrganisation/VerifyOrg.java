package com.example.Hr.Hrbp.verifyOrganisation;

import com.example.Hr.Hrbp.Organisation.OrganisationEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity

public class VerifyOrg {
	
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private long id;
	private String companyEmailId;
	private String password;
	
	@ManyToOne()
	@JoinColumn(name = "org_id")
	private OrganisationEntity organisation;
	
	
	
	public OrganisationEntity getOrganisation() {
		return organisation;
	}
	public void setOrganisation(OrganisationEntity organisation) {
		this.organisation = organisation;
	}
	public long getId() {
		return id;
	}
	public void setId(long id) {
		this.id = id;
	}
	public String getCompanyEmailId() {
		return companyEmailId;
	}
	public void setCompanyEmailId(String companyEmailId) {
		this.companyEmailId = companyEmailId;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	
	
	public VerifyOrg(long id, String companyEmailId, String password) {
		super();
		this.id = id;
		this.companyEmailId = companyEmailId;
		this.password = password;
	}
	public VerifyOrg() {
		super();
	}
	
	
	
	

}
