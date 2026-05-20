package com.example.Hr.Hrbp.Holiday;

import com.example.Hr.Hrbp.Organisation.OrganisationEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="holidayCalender")
public class HolidayCalender {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private long holidayId;
	private String holidayName;
	private String holidayDate;
	
	@ManyToOne()
    private OrganisationEntity organisation;

	public long getHolidayId() {
		return holidayId;
	}
	public void setHolidayId(long holidayId) {
		this.holidayId = holidayId;
	}
	public String getHolidayName() {
		return holidayName;
	}
	public void setHolidayName(String holidayName) {
		this.holidayName = holidayName;
	}
	public String getHolidayDate() {
		return holidayDate;
	}
	public void setHolidayDate(String holidayDate) {
		this.holidayDate = holidayDate;
	}
	
	public OrganisationEntity getOrganisation() {
		return organisation;
	}
	public void setOrganisation(OrganisationEntity organisation) {
		this.organisation = organisation;
	}
	public HolidayCalender(long holidayId, String holidayName, String holidayDate) {
		super();
		this.holidayId = holidayId;
		this.holidayName = holidayName;
		this.holidayDate = holidayDate;
	}
	public HolidayCalender() {
		super();
	}
	
	


}
