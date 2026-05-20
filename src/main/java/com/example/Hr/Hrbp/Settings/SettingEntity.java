package com.example.Hr.Hrbp.Settings;

import com.example.Hr.Hrbp.Organisation.OrganisationEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table
public class SettingEntity {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private long sId;
	private String shiftType;
	private String startTime;
	private String endTime;
	
	@ManyToOne()
    private OrganisationEntity organisation;
	
	public long getsId() {
		return sId;
	}
	public void setsId(long sId) {
		this.sId = sId;
	}
	public String getShiftType() {
		return shiftType;
	}
	public void setShiftType(String shiftType) {
		this.shiftType = shiftType;
	}
	public String getStartTime() {
		return startTime;
	}
	public void setStartTime(String startTime) {
		this.startTime = startTime;
	}
	
	
	
	public String getEndTime() {
		return endTime;
	}
	public void setEndTime(String endTime) {
		this.endTime = endTime;
	}
	public OrganisationEntity getOrganisation() {
		return organisation;
	}
	public void setOrganisation(OrganisationEntity organisation) {
		this.organisation = organisation;
	}
	public SettingEntity() {
		super();
	}
	

}
