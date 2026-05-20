package com.example.Hr.Hrbp.Organisation;
 
 
import java.util.List;

import com.example.Hr.Hrbp.Attendance.Attendance;
import com.example.Hr.Hrbp.Authentication.user.Role;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntity;
import com.example.Hr.Hrbp.Holiday.HolidayCalender;
import com.example.Hr.Hrbp.LeaveRequest.LeaveRequestEntity;
import com.example.Hr.Hrbp.Managers.Managers;
import com.example.Hr.Hrbp.Settings.SettingEntity;
import com.example.Hr.Hrbp.verifyOrganisation.VerifyOrg;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name="organisation_reg",uniqueConstraints = {
	    @UniqueConstraint(columnNames = {"companyEmailId"}),
	    @UniqueConstraint(columnNames = {"primaryContact"}),
	    @UniqueConstraint(columnNames = {"companyName"}),})
public class OrganisationEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@JoinColumn(name = "org_id")
	private long OrgId;
	@Column(columnDefinition = "LONGBLOB")
	private byte[] companyLogo;
	
	@Column(columnDefinition = "LONGBLOB")
	private byte[] companyStamp;
	
	@Column(unique = true)
	private String companyName;
	@Column(unique = true)
	private String companyEmailId;
	private String password;
	@Column(unique = true)
	private String primaryContact;
	private String secondaryContact;
	private String gstIn;
	private String companyAddress;
	private String businessType;
	private String state;
	private String city;
	private String pincode;
	private double latitude;
	private double longitude;
	private double radius;

	@Enumerated(EnumType.STRING)
	private Role role;  // ORGANIZATION

	private String organizationId;

	@OneToMany(mappedBy="organisation")
	@JsonIgnore
	private List<EmployeeRegEntity> employees;
	
	@OneToMany(mappedBy="organisation")
	@JsonIgnore
	private List<SettingEntity> settingEntity;
	
	@OneToMany(mappedBy="organisation")
	@JsonIgnore
	private List<VerifyOrg> verifyOrg;
	
	@OneToMany(mappedBy="organisation")
	@JsonIgnore
	private List<LeaveRequestEntity> leavRequests;
	
	@OneToMany(mappedBy="organisation")
	@JsonIgnore
	private List<HolidayCalender> holidayCalender;
	
	@OneToMany(mappedBy="organisation")
	@JsonIgnore
	private List<Attendance> attendances;
 
	@OneToMany(mappedBy="organisation")
	@JsonIgnore
	private List<Managers> managers;
	
 
	public List<VerifyOrg> getVerifyOrg() {
		return verifyOrg;
	}


	public void setVerifyOrg(List<VerifyOrg> verifyOrg) {
		this.verifyOrg = verifyOrg;
	}

	public List<Attendance> getAttendances() {
		return attendances;
	}


	public void setAttendances(List<Attendance> attendances) {
		this.attendances = attendances;
	}


	public List<HolidayCalender> getHolidayCalender() {
		return holidayCalender;
	}


	public void setHolidayCalender(List<HolidayCalender> holidayCalender) {
		this.holidayCalender = holidayCalender;
	}


	public List<LeaveRequestEntity> getLeavRequests() {
		return leavRequests;
	}


	public void setLeavRequests(List<LeaveRequestEntity> leavRequests) {
		this.leavRequests = leavRequests;
	}


	public String getCompanyEmailId() {
		return companyEmailId;
	}
 
 
	public void setCompanyEmailId(String companyEmailId) {
		this.companyEmailId = companyEmailId;
	}
 
 
	public long getOrgId() {
		return OrgId;
	}
	
 
 
	public double getRadius() {
		return radius;
	}
	


	public List<SettingEntity> getSettingEntity() {
		return settingEntity;
	}


	public void setSettingEntity(List<SettingEntity> settingEntity) {
		this.settingEntity = settingEntity;
	}


	public void setRadius(double radius) {
		this.radius = radius;
	}


	public void setOrgId(long orgId) {
		OrgId = orgId;
	}
	public byte[] getCompanyStamp() {
		return companyStamp;
	}
 
 
	public void setCompanyStamp(byte[] companyStamp) {
		this.companyStamp = companyStamp;
	}
 
 
	public byte[] getCompanyLogo() {
        return companyLogo;
    }
 
    public void setCompanyLogo(byte[] companyLogo) {
        this.companyLogo = companyLogo;
    }
 
	
 
 
	
 
 
	public String getPrimaryContact() {
		return primaryContact;
	}


	public void setPrimaryContact(String primaryContact) {
		this.primaryContact = primaryContact;
	}


	public String getSecondaryContact() {
		return secondaryContact;
	}


	public void setSecondaryContact(String secondaryContact) {
		this.secondaryContact = secondaryContact;
	}


	public String getGstIn() {
		return gstIn;
	}


	public void setGstIn(String gstIn) {
		this.gstIn = gstIn;
	}


	public String getCompanyName() {
		return companyName;
	}
 
 
	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}
 
 
	public String getCompanyAddress() {
		return companyAddress;
	}
 
 
	public void setCompanyAddress(String companyAddress) {
		this.companyAddress = companyAddress;
	}
 
 
	public String getBusinessType() {
		return businessType;
	}
 
 
	public void setBusinessType(String businessType) {
		this.businessType = businessType;
	}
 
 
	public String getState() {
		return state;
	}
 
 
	public void setState(String state) {
		this.state = state;
	}
 
 
	public String getCity() {
		return city;
	}
 
 
	public void setCity(String city) {
		this.city = city;
	}
 
 
	public String getPincode() {
		return pincode;
	}
 
 
	public void setPincode(String pincode) {
		this.pincode = pincode;
	}
 
 
	public List<EmployeeRegEntity> getEmployees() {
		return employees;
	}
 
 
	public void setEmployees(List<EmployeeRegEntity> employees) {
		this.employees = employees;
	}

 
 
	public String getPassword() {
		return password;
	}
 
 
	public void setPassword(String password) {
		this.password = password;
	}
 

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

	public String getOrganizationId() {
		return organizationId;
	}

	public void setOrganizationId(String organizationId) {
		this.organizationId = organizationId;
	}

	public OrganisationEntity() {
		super();
	}
	
	


	public double getLatitude() {
		return latitude;
	}


	public void setLatitude(double latitude) {
		this.latitude = latitude;
	}


	public double getLongitude() {
		return longitude;
	}


	public void setLongitude(double longitude) {
		this.longitude = longitude;
	}
	
	


	public List<Managers> getManagers() {
		return managers;
	}


	public void setManagers(List<Managers> managers) {
		this.managers = managers;
	}


	public OrganisationEntity(long orgId, byte[] companyLogo, byte[] companyStamp, String companyName,
			String companyEmailId, String password, String primaryContact, String secondaryContact, String gstIn,
			String companyAddress, String businessType, String state, String city, String pincode,
			List<EmployeeRegEntity> employees) {
		super();
		OrgId = orgId;
		this.companyLogo = companyLogo;
		this.companyStamp = companyStamp;
		this.companyName = companyName;
		this.companyEmailId = companyEmailId;
		this.password = password;
		this.primaryContact = primaryContact;
		this.secondaryContact = secondaryContact;
		this.gstIn = gstIn;
		this.companyAddress = companyAddress;
		this.businessType = businessType;
		this.state = state;
		this.city = city;
		this.pincode = pincode;
		this.employees = employees;
	}
 
 
	
}