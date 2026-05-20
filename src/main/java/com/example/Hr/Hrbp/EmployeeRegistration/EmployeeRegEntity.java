package com.example.Hr.Hrbp.EmployeeRegistration;


import java.util.List;

import com.example.Hr.Hrbp.Attendance.Attendance;
import com.example.Hr.Hrbp.Authentication.user.Role;
import com.example.Hr.Hrbp.LeaveRequest.LeaveRequestEntity;
import com.example.Hr.Hrbp.Managers.Managers;
import com.example.Hr.Hrbp.Organisation.OrganisationEntity;
import com.example.Hr.Hrbp.emailOTPverification.User;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;

@Entity
@Table(name="employee_reg" ,uniqueConstraints = {
	    @UniqueConstraint(columnNames = {"emailId"}),
	    @UniqueConstraint(columnNames = {"contactNumber1"}) })
public class EmployeeRegEntity {
	
	@Id	
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long empId;
	//Basic
	private String prefix;
	private String firstName;
	private String lastName;
	private String employeeId;
	private String password;
	
	@Column(unique = true)
	private String emailId;
	@Column(unique = true)
	private String contactNumber1;
	private String gender;
	private String dateofBirth;
	private String bloodGroup;
	private String nationality;
	private String workEmail;
	private String joiningDate;
	private String hno;
	private String city;
	private String state;
	
	//personal Details

	private String maritalStatus;
	private String contactNumber2;
	
	 //Family details
	private String fatherName;
	private String motherName;

	//Education Qualification
	
	private String higherQualification;

	private String shift;



	//personal Details
	private String aadharNumber;
	private String panNumber;
	private String passportNo;
	private String uan;



	//previous experience
	private String previousCompanyName;
	private String previousExperience;
	private String department;
	private String designation;
	private double currentCtc;



	//BankDetails
	private String bankName;
	private String bankAccount;
	private String ifscCode;
	private String bankBranch;


	//Salary Break down

	private double bonus;
	private double otherEarnings;
	private double workBasisPay;
	private double overTime;
	private double incentive;
	private double tax;
	private double pf;
	private double loanRepayment;
	private double earlyLeavingFine;
	private double lateComingFine;
	private double otherDeductions;
	private double hra;
	private double dra;
	private double petrolAllowance;
	private double foodAllowance;
	private double basicSalary;



	@Enumerated(EnumType.STRING)
	private Role role;  // ORGANIZATION
	
	
	//Documents
	@Column(columnDefinition = "LONGBLOB")
	private byte[] profilePic;

	private boolean verified;
	
	private String workStatus;
	@ManyToOne()
	@JoinColumn(name = "org_id")
	private OrganisationEntity organisation;

	@ManyToOne()
	private Managers manager;
	
	@OneToMany(mappedBy="employee",cascade = CascadeType.REMOVE,orphanRemoval = true)
	
	@JsonIgnore
	private List<LeaveRequestEntity> leaveRequests;
	
	@OneToMany(mappedBy = "employee", cascade = CascadeType.REMOVE,orphanRemoval = true)
	@JsonIgnore
	private List<Attendance> attendances;
	
	
	@OneToMany(mappedBy="employee",cascade = CascadeType.REMOVE,orphanRemoval = true)
	@JsonIgnore
	private List<User> users;
	
	

	
	


		public long getEmpId() {
		return empId;
	}

	public void setEmpId(long empId) {
		this.empId = empId;
	}

	public String getPrefix() {
		return prefix;
	}


	public void setPrefix(String prefix) {
		this.prefix = prefix;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getEmployeeId() {
		return employeeId;
	}

	public void setEmployeeId(String employeeId) {
		this.employeeId = employeeId;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getEmailId() {
		return emailId;
	}

	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}

	public String getContactNumber1() {
		return contactNumber1;
	}

	public void setContactNumber1(String contactNumber1) {
		this.contactNumber1 = contactNumber1;
	}

	public String getGender() {
		return gender;
	}


	public void setGender(String gender) {
		this.gender = gender;
	}

	public String getDateofBirth() {
		return dateofBirth;
	}

	public void setDateofBirth(String dateofBirth) {
		this.dateofBirth = dateofBirth;
	}

	public String getBloodGroup() {
		return bloodGroup;
	}

	public void setBloodGroup(String bloodGroup) {
		this.bloodGroup = bloodGroup;
	}

	public String getNationality() {
		return nationality;
	}

	public void setNationality(String nationality) {
		this.nationality = nationality;
	}

	public String getWorkEmail() {
		return workEmail;
	}

	public void setWorkEmail(String workEmail) {
		this.workEmail = workEmail;
	}

	public String getJoiningDate() {
		return joiningDate;
	}

	public void setJoiningDate(String joiningDate) {
		this.joiningDate = joiningDate;
	}

	public String getHno() {
		return hno;
	}

	public void setHno(String hno) {
		this.hno = hno;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public String getMaritalStatus() {
		return maritalStatus;
	}

	public void setMaritalStatus(String maritalStatus) {
		this.maritalStatus = maritalStatus;
	}

	public String getContactNumber2() {
		return contactNumber2;
	}

	public void setContactNumber2(String contactNumber2) {
		this.contactNumber2 = contactNumber2;
	}

	public String getFatherName() {
		return fatherName;
	}

	public void setFatherName(String fatherName) {
		this.fatherName = fatherName;
	}

	public String getMotherName() {
		return motherName;
	}

	public void setMotherName(String motherName) {
		this.motherName = motherName;
	}

	public String getHigherQualification() {
		return higherQualification;
	}

	public void setHigherQualification(String higherQualification) {
		this.higherQualification = higherQualification;
	}

	public String getShift() {
		return shift;
	}

	public void setShift(String shift) {
		this.shift = shift;
	}

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

	public byte[] getProfilePic() {
		return profilePic;
	}

	public void setProfilePic(byte[] profilePic) {
		this.profilePic = profilePic;
	}

	public boolean isVerified() {
		return verified;
	}

	public void setVerified(boolean verified) {
		this.verified = verified;
	}

	public String getWorkStatus() {
		return workStatus;
	}


	public void setWorkStatus(String workStatus) {
		this.workStatus = workStatus;
	}

	public OrganisationEntity getOrganisation() {
		return organisation;
	}

	public void setOrganisation(OrganisationEntity organisation) {
		this.organisation = organisation;
	}

	public Managers getManager() {
		return manager;
	}

	public void setManager(Managers manager) {
		this.manager = manager;
	}

	public List<LeaveRequestEntity> getLeaveRequests() {
		return leaveRequests;
	}

	public void setLeaveRequests(List<LeaveRequestEntity> leaveRequests) {
		this.leaveRequests = leaveRequests;
	}

	public List<Attendance> getAttendances() {
		return attendances;
	}

	public void setAttendances(List<Attendance> attendances) {
		this.attendances = attendances;
	}

	public List<User> getUsers() {
		return users;
	}

	public void setUsers(List<User> users) {
		this.users = users;
	}

		public EmployeeRegEntity() {
		super();
	}

	public String getAadharNumber() {
		return aadharNumber;
	}

	public void setAadharNumber(String aadharNumber) {
		this.aadharNumber = aadharNumber;
	}

	public String getPanNumber() {
		return panNumber;
	}

	public void setPanNumber(String panNumber) {
		this.panNumber = panNumber;
	}

	public String getPassportNo() {
		return passportNo;
	}

	public void setPassportNo(String passportNo) {
		this.passportNo = passportNo;
	}

	public String getUan() {
		return uan;
	}

	public void setUan(String uan) {
		this.uan = uan;
	}

	public String getPreviousCompanyName() {
		return previousCompanyName;
	}

	public void setPreviousCompanyName(String previousCompanyName) {
		this.previousCompanyName = previousCompanyName;
	}

	public String getPreviousExperience() {
		return previousExperience;
	}

	public void setPreviousExperience(String previousExperience) {
		this.previousExperience = previousExperience;
	}

	public String getDepartment() {
		return department;
	}

	public void setDepartment(String department) {
		this.department = department;
	}

	public String getDesignation() {
		return designation;
	}

	public void setDesignation(String designation) {
		this.designation = designation;
	}

	public double getCurrentCtc() {
		return currentCtc;
	}

	public void setCurrentCtc(double currentCtc) {
		this.currentCtc = currentCtc;
	}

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

	public double getBonus() {
		return bonus;
	}

	public void setBonus(double bonus) {
		this.bonus = bonus;
	}

	public double getOtherEarnings() {
		return otherEarnings;
	}

	public void setOtherEarnings(double otherEarnings) {
		this.otherEarnings = otherEarnings;
	}

	public double getWorkBasisPay() {
		return workBasisPay;
	}

	public void setWorkBasisPay(double workBasisPay) {
		this.workBasisPay = workBasisPay;
	}

	public double getOverTime() {
		return overTime;
	}

	public void setOverTime(double overTime) {
		this.overTime = overTime;
	}

	public double getIncentive() {
		return incentive;
	}

	public void setIncentive(double incentive) {
		this.incentive = incentive;
	}

	public double getTax() {
		return tax;
	}

	public void setTax(double tax) {
		this.tax = tax;
	}

	public double getPf() {
		return pf;
	}

	public void setPf(double pf) {
		this.pf = pf;
	}

	public double getLoanRepayment() {
		return loanRepayment;
	}

	public void setLoanRepayment(double loanRepayment) {
		this.loanRepayment = loanRepayment;
	}

	public double getEarlyLeavingFine() {
		return earlyLeavingFine;
	}

	public void setEarlyLeavingFine(double earlyLeavingFine) {
		this.earlyLeavingFine = earlyLeavingFine;
	}

	public double getLateComingFine() {
		return lateComingFine;
	}

	public void setLateComingFine(double lateComingFine) {
		this.lateComingFine = lateComingFine;
	}

	public double getOtherDeductions() {
		return otherDeductions;
	}

	public void setOtherDeductions(double otherDeductions) {
		this.otherDeductions = otherDeductions;
	}

	public double getHra() {
		return hra;
	}

	public void setHra(double hra) {
		this.hra = hra;
	}

	public double getDra() {
		return dra;
	}

	public void setDra(double dra) {
		this.dra = dra;
	}

	public double getPetrolAllowance() {
		return petrolAllowance;
	}

	public void setPetrolAllowance(double petrolAllowance) {
		this.petrolAllowance = petrolAllowance;
	}

	public double getFoodAllowance() {
		return foodAllowance;
	}

	public void setFoodAllowance(double foodAllowance) {
		this.foodAllowance = foodAllowance;
	}

	public double getBasicSalary() {
		return basicSalary;
	}

	public void setBasicSalary(double basicSalary) {
		this.basicSalary = basicSalary;
	}
}