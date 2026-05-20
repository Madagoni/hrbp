package com.example.Hr.Hrbp.EmployeeRegistration;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

public class SalaryBreakdown {
	
	@Id	
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long empId;
	
	private long bonus;
	private long otherEarnings;
	private long workBasisPay;
	private long overTime;
	private long incentive;
	private long tax;
	private long pf;
	private long loanRepayment;
	private long earlyLeavingFine;
	private long lateComingFine;
	private long otherDeductions;
	private long hra;
	private long dra;
	private long petrolAllowance;
	private long foodAllowance;
	private long basicSalary;
	
	
	public long getEmpId() {
		return empId;
	}
	public void setEmpId(long empId) {
		this.empId = empId;
	}
	public long getBonus() {
		return bonus;
	}
	public void setBonus(long bonus) {
		this.bonus = bonus;
	}
	public long getOtherEarnings() {
		return otherEarnings;
	}
	public void setOtherEarnings(long otherEarnings) {
		this.otherEarnings = otherEarnings;
	}
	public long getWorkBasisPay() {
		return workBasisPay;
	}
	public void setWorkBasisPay(long workBasisPay) {
		this.workBasisPay = workBasisPay;
	}
	public long getOverTime() {
		return overTime;
	}
	public void setOverTime(long overTime) {
		this.overTime = overTime;
	}
	public long getIncentive() {
		return incentive;
	}
	public void setIncentive(long incentive) {
		this.incentive = incentive;
	}
	public long getTax() {
		return tax;
	}
	public void setTax(long tax) {
		this.tax = tax;
	}
	public long getPf() {
		return pf;
	}
	public void setPf(long pf) {
		this.pf = pf;
	}
	public long getLoanRepayment() {
		return loanRepayment;
	}
	public void setLoanRepayment(long loanRepayment) {
		this.loanRepayment = loanRepayment;
	}
	public long getEarlyLeavingFine() {
		return earlyLeavingFine;
	}
	public void setEarlyLeavingFine(long earlyLeavingFine) {
		this.earlyLeavingFine = earlyLeavingFine;
	}
	public long getLateComingFine() {
		return lateComingFine;
	}
	public void setLateComingFine(long lateComingFine) {
		this.lateComingFine = lateComingFine;
	}
	public long getOtherDeductions() {
		return otherDeductions;
	}
	public void setOtherDeductions(long otherDeductions) {
		this.otherDeductions = otherDeductions;
	}
	public long getHra() {
		return hra;
	}
	public void setHra(long hra) {
		this.hra = hra;
	}
	public long getDra() {
		return dra;
	}
	public void setDra(long dra) {
		this.dra = dra;
	}
	public long getPetrolAllowance() {
		return petrolAllowance;
	}
	public void setPetrolAllowance(long petrolAllowance) {
		this.petrolAllowance = petrolAllowance;
	}
	public long getFoodAllowance() {
		return foodAllowance;
	}
	public void setFoodAllowance(long foodAllowance) {
		this.foodAllowance = foodAllowance;
	}
	public long getBasicSalary() {
		return basicSalary;
	}
	public void setBasicSalary(long basicSalary) {
		this.basicSalary = basicSalary;
	}
	
	public SalaryBreakdown(long empId, long bonus, long otherEarnings, long workBasisPay, long overTime, long incentive,
			long tax, long pf, long loanRepayment, long earlyLeavingFine, long lateComingFine, long otherDeductions,
			long hra, long dra, long petrolAllowance, long foodAllowance, long basicSalary) {
		super();
		this.empId = empId;
		this.bonus = bonus;
		this.otherEarnings = otherEarnings;
		this.workBasisPay = workBasisPay;
		this.overTime = overTime;
		this.incentive = incentive;
		this.tax = tax;
		this.pf = pf;
		this.loanRepayment = loanRepayment;
		this.earlyLeavingFine = earlyLeavingFine;
		this.lateComingFine = lateComingFine;
		this.otherDeductions = otherDeductions;
		this.hra = hra;
		this.dra = dra;
		this.petrolAllowance = petrolAllowance;
		this.foodAllowance = foodAllowance;
		this.basicSalary = basicSalary;
	}
	public SalaryBreakdown() {
		super();
	}
	
	
	

}
