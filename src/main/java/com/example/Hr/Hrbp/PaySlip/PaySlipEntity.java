package com.example.Hr.Hrbp.PaySlip;

import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntity;
import com.example.Hr.Hrbp.Managers.Managers;
import com.example.Hr.Hrbp.Organisation.OrganisationEntity;
import jakarta.persistence.*;

import java.time.LocalDate;


@Entity
@Table(name="payslip")
public class PaySlipEntity {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private int id;
	private String employeeId;
	private String firstName;
	private String lastName;
	private String contactNumber1;
	private String designation;
	private String dateOfJoining;
	private int noOfDaysPresent;
	
	private String department;
	private String bankName;
	private String accountNo;
	private String panNo;
	private String uanNo;
	private int noOfDaysAbsent;
	private double totalpay;
	private double basicSalary;
	private double bonus;
	private double otherEarnings;
	private double HRA;
	private double dra;
	private double overTime;
	private double incentive;
	private double tax;
	private double pf;
	private double loanRepayment;
	private double earlyLeavingFine;
	private double lateComingFine;
	private double otherDeduction;
	private double totalDeduction;
	private double netPay;
	//private byte[] paySlipPdf;
	private LocalDate generatedDate;
	
	@ManyToOne
	private EmployeeRegEntity employee;

	@ManyToOne
	private Managers managers;
	
	 @ManyToOne()
	    private OrganisationEntity organisation;
	

	
	public int getId() {
		return id;
	}



	public void setId(int id) {
		this.id = id;
	}



	public String getEmployeeId() {
		return employeeId;
	}



	public void setEmployeeId(String employeeId) {
		this.employeeId = employeeId;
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



	public String getContactNumber1() {
		return contactNumber1;
	}



	public void setContactNumber1(String contactNumber1) {
		this.contactNumber1 = contactNumber1;
	}



	public String getDesignation() {
		return designation;
	}



	public void setDesignation(String designation) {
		this.designation = designation;
	}



	public String getDateOfJoining() {
		return dateOfJoining;
	}



	public void setDateOfJoining(String dateOfJoining) {
		this.dateOfJoining = dateOfJoining;
	}



	public int getNoOfDaysPresent() {
		return noOfDaysPresent;
	}



	public void setNoOfDaysPresent(int noOfDaysPresent) {
		this.noOfDaysPresent = noOfDaysPresent;
	}



	public String getDepartment() {
		return department;
	}



	public void setDepartment(String department) {
		this.department = department;
	}



	public String getBankName() {
		return bankName;
	}



	public void setBankName(String bankName) {
		this.bankName = bankName;
	}



	public String getAccountNo() {
		return accountNo;
	}



	public void setAccountNo(String accountNo) {
		this.accountNo = accountNo;
	}



	public String getPanNo() {
		return panNo;
	}



	public void setPanNo(String panNo) {
		this.panNo = panNo;
	}



	public String getUanNo() {
		return uanNo;
	}



	public void setUanNo(String uanNo) {
		this.uanNo = uanNo;
	}



	public int getNoOfDaysAbsent() {
		return noOfDaysAbsent;
	}



	public void setNoOfDaysAbsent(int noOfDaysAbsent) {
		this.noOfDaysAbsent = noOfDaysAbsent;
	}



	public double getTotalpay() {
		return totalpay;
	}



	public void setTotalpay(double totalpay) {
		this.totalpay = totalpay;
	}



	public double getBasicSalary() {
		return basicSalary;
	}



	public void setBasicSalary(double basicSalary) {
		this.basicSalary = basicSalary;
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



	public double getHRA() {
		return HRA;
	}



	public void setHRA(double hRA) {
		HRA = hRA;
	}



	public double getDra() {
		return dra;
	}



	public void setDra(double dra) {
		this.dra = dra;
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



	public double getOtherDeduction() {
		return otherDeduction;
	}



	public void setOtherDeduction(double otherDeduction) {
		this.otherDeduction = otherDeduction;
	}



	public double getTotalDeduction() {
		return totalDeduction;
	}



	public void setTotalDeduction(double totalDeduction) {
		this.totalDeduction = totalDeduction;
	}



	public double getNetPay() {
		return netPay;
	}



	public void setNetPay(double netPay) {
		this.netPay = netPay;
	}



	public LocalDate getGeneratedDate() {
		return generatedDate;
	}



	public void setGeneratedDate(LocalDate generatedDate) {
		this.generatedDate = generatedDate;
	}



	public EmployeeRegEntity getEmployee() {
		return employee;
	}



	public void setEmployee(EmployeeRegEntity employee) {
		this.employee = employee;
	}



	public OrganisationEntity getOrganisation() {
		return organisation;
	}



	public void setOrganisation(OrganisationEntity organisation) {
		this.organisation = organisation;
	}



	public PaySlipEntity() {
		super();
	}


	public Managers getManagers() {
		return managers;
	}

	public void setManagers(Managers managers) {
		this.managers = managers;
	}
}