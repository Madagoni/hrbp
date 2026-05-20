package com.example.Hr.Hrbp.PaySlip;

import com.example.Hr.Hrbp.Attendance.AttendanceService;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntity;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegRepository;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeUtil;
import com.example.Hr.Hrbp.Holiday.HolidayCalender;
import com.example.Hr.Hrbp.Holiday.HolidayRepo;
import com.example.Hr.Hrbp.LeaveRequest.LeaveRequestEntity;
import com.example.Hr.Hrbp.LeaveRequest.LeaveRequestService;
import com.example.Hr.Hrbp.Managers.ManagerRepo;
import com.example.Hr.Hrbp.Managers.Managers;
import com.example.Hr.Hrbp.Organisation.OrganisationEntity;
import com.example.Hr.Hrbp.Organisation.OrganisationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
public class PaySlipService {
	@Autowired
	private PaySlipRepo payslipRepo;

	@Autowired
	private EmployeeRegRepository employeeRepo;

	@Autowired
	private AttendanceService attendanceService;

	@Autowired
	private LeaveRequestService leaveService;

	 @Autowired
	    private EmployeeUtil employeeUtil;

	 @Autowired
		private HolidayRepo holidayRepo;
	 @Autowired
	 private OrganisationRepository orgRepo;
	@Autowired
	private ManagerRepo managerRepo;

	////////////  no of Days in a month of particular year   /////////
	  public int getDaysInMonth(int year, int month) {
	        // Create a YearMonth object with the provided year and month
	        YearMonth yearMonth = YearMonth.of(year, month);

	        // Get the number of days in the month
	        return yearMonth.lengthOfMonth();
	    }


	  ////////// no of sundays in a month  //////////

	  public int getNumberOfSundaysUpToCurrentDate(int year, int month) {
		    // Create a YearMonth object for the specified year and month
		    YearMonth yearMonth = YearMonth.of(year, month);

		    // Start from the first day of the month
		    LocalDate firstDayOfMonth = yearMonth.atDay(1);

		    // Get the current date
		    LocalDate currentDate = LocalDate.now();

		    // Initialize a counter for Sundays
		    int sundayCount = 0;

		    // Iterate over each day of the month
		    for (int day = 1; day <= yearMonth.lengthOfMonth(); day++) {
		        LocalDate currentDay = firstDayOfMonth.withDayOfMonth(day);

		        // Stop if the current day is after the current date
		        if (currentDay.isAfter(currentDate)) {
		            break;
		        }

		        // Check if the current day is a Sunday
		        if (currentDay.getDayOfWeek() == DayOfWeek.SUNDAY) {
		            sundayCount++;
		        }
		    }

		    return sundayCount;
		}

  ////////// no of Holidays in a month  //////////

	  public int getNumberOfHolidaysUptoCurrentDate(int year, int month) {
		    // Create a YearMonth object for the specified year and month
		    YearMonth yearMonth = YearMonth.of(year, month);

		    // Start from the first day of the month
		    LocalDate firstDayOfMonth = yearMonth.atDay(1);

		    // Get the current date
		    LocalDate currentDate = LocalDate.now();

		    // Initialize a counter for Holidays
		    int holidaysCount = 0;

		    // Fetch the list of holidays
		    List<HolidayCalender> holidays = getHolidays();

		    // Iterate over each day of the month
		    for (int day = 1; day <= yearMonth.lengthOfMonth(); day++) {
		        LocalDate currentDay = firstDayOfMonth.withDayOfMonth(day);

		        // Stop if the current day is after the current date
		        if (currentDay.isAfter(currentDate)) {
		            break;
		        }

		        // Check if the current day is in the list of holidays
		        boolean isHoliday = holidays.stream()
		            .anyMatch(holiday -> LocalDate.parse(holiday.getHolidayDate()).equals(currentDay));

		        if (isHoliday) {
		            holidaysCount++;
		        }
		    }

		    return holidaysCount;
		}

//////////no of SickDays  in a month  //////////

	  public int getSickPaid(EmployeeRegEntity emp, int year, int month) {
		    // Create a YearMonth object for the specified year and month
		    YearMonth yearMonth = YearMonth.of(year, month);

		    // Get the current date
		    LocalDate currentDate = LocalDate.now();

		    // Initialize a counter for sick leaves
		    int sickCount = 0;

		    // Fetch the list of leave requests for the employee in the specified year and month
		    List<LeaveRequestEntity> sickLeaves = leaveService.getsLeaveRequestsByEmployeeAndYearAndMonth(emp, year, month);

		    // Iterate over the leave requests
		    for (LeaveRequestEntity leave : sickLeaves) {
		        // Check if the leave type is "Sick" and status is approved
		        if ("sick".equalsIgnoreCase(leave.getLeaveType()) && "Approved".equalsIgnoreCase(leave.getStatus())) {
		            // Ensure the leave days fall within the current month
		            LocalDate leaveStartDate = leave.getStartDate();
		            LocalDate leaveEndDate = leave.getEndDate();

		            // Ensure the leave days are within the current year and month
		            LocalDate monthStart = yearMonth.atDay(1);
		            LocalDate monthEnd = yearMonth.atEndOfMonth();

		            LocalDate effectiveStartDate = leaveStartDate.isBefore(monthStart) ? monthStart : leaveStartDate;
		            LocalDate effectiveEndDate = leaveEndDate.isAfter(monthEnd) ? monthEnd : leaveEndDate;

		            // Count the sick leave days within the specified month
		            sickCount += effectiveStartDate.datesUntil(effectiveEndDate.plusDays(1)).count();
		        }
		    }

		    return sickCount;
		}


	public int getSickPaid(Managers manager, int year, int month) {
		// Create a YearMonth object for the specified year and month
		YearMonth yearMonth = YearMonth.of(year, month);

		// Initialize a counter for sick leaves
		int sickCount = 0;

		// Fetch the list of leave requests for the manager in the specified year and month
		List<LeaveRequestEntity> sickLeaves =
				leaveService.getsLeaveRequestsByManagerAndYearAndMonth(manager, year, month);

		// Iterate over the leave requests
		for (LeaveRequestEntity leave : sickLeaves) {
			// Check if the leave type is "Sick" and status is approved
			if ("sick".equalsIgnoreCase(leave.getLeaveType()) &&
					"Approved".equalsIgnoreCase(leave.getStatus())) {

				// Ensure the leave days fall within the given month
				LocalDate leaveStartDate = leave.getStartDate();
				LocalDate leaveEndDate = leave.getEndDate();

				LocalDate monthStart = yearMonth.atDay(1);
				LocalDate monthEnd = yearMonth.atEndOfMonth();

				// Adjust the leave range to stay within this month
				LocalDate effectiveStartDate = leaveStartDate.isBefore(monthStart) ? monthStart : leaveStartDate;
				LocalDate effectiveEndDate = leaveEndDate.isAfter(monthEnd) ? monthEnd : leaveEndDate;

				// Count days in range
				sickCount += effectiveStartDate.datesUntil(effectiveEndDate.plusDays(1)).count();
			}
		}

		return sickCount;
	}



	///////////////////   get the payslip By month  /////////////////
	public Dto getPaySlipByMonth(String employeeId,int month,int year) {


		EmployeeRegEntity emp = employeeRepo.findByEmployeeId(employeeId).orElse(null);
		if (emp==null) {
			throw new RuntimeException("Employee not found with ID:" +employeeId);
		}

		PaySlipEntity existingPayslip = payslipRepo.findByEmployeeIdAndGeneratedDateMonthAndYear(employeeId, month, year);

		double ctc=emp.getCurrentCtc();
	    double numericCtc = ctc;

	    long noOfPresentDays=attendanceService.countAttendanceByMonthAndYearPresent(emp, year, month);
	  //  System.out.println("no of present:"+noOfPresentDays);
	    long noOfHalfDays=attendanceService.countHalfDaysAttendance(emp.getEmployeeId(), year, month);

	 //   System.out.println("noOdHalfDays :"+noOfHalfDays);

	    long fullDays = noOfHalfDays/2;
	  //  System.out.println("fullDays :"+fullDays);

	    long remainingHalfDay= noOfHalfDays%2;
	  //  System.out.println("remainingHalfDay :"+remainingHalfDay);

	    long noOfAbsentDays=leaveService.calculateTotalLeaveDays(emp, year, month);

	  //  System.out.println("noOfAbsentDays :"+noOfAbsentDays);

	    long noOfDaysInMonth=(long)getDaysInMonth(year,month);
	    // System.out.println("total days :"+noOfDaysInMonth);

	    long noOfSundays=(long)getNumberOfSundaysUpToCurrentDate(year,month);

	 //   System.out.println("noOfSundays :"+noOfSundays);

	    long noOfHolidays = (long)getNumberOfHolidaysUptoCurrentDate(year,month);
	 //   System.out.println("noOfHolidays :"+noOfHolidays);


	    long sickPaid = (long)getSickPaid(emp,year,month);
	 //   System.out.println("sickPaid :"+sickPaid);

	    long paidLeave = 0;
	    if(sickPaid >=1) {
	    	paidLeave++;
	    }

	    long  actualPresent = noOfPresentDays+fullDays+noOfHolidays+noOfSundays;
	    noOfPresentDays +=noOfSundays;
	   // System.out.println("sundays+present"+noOfPresentDays);
	    noOfPresentDays +=noOfHolidays;
	    noOfPresentDays +=paidLeave;
	  //  System.out.println("paidDays"+noOfPresentDays);

	    long days=noOfPresentDays+fullDays;
	    double number = numericCtc;
	  //  System.out.println("number :"+number);
	    double m=number/12;
	  //  System.out.println("month :"+m);
	    double day = m/noOfDaysInMonth;
	  //  System.out.println("day :"+day);
	    double halfDayAmount = remainingHalfDay*(day/2);
	    double amount = day*days;
	    long absent=noOfDaysInMonth-actualPresent;



        if(existingPayslip !=null) {
        	existingPayslip.setBonus(existingPayslip.getBonus());
//        	existingEmployee.setOtherDeductions(otherDeductions);

        	existingPayslip.setOverTime(emp.getOverTime());
        	existingPayslip.setIncentive(emp.getIncentive());
        	existingPayslip.setTax(emp.getTax());
        	existingPayslip.setPf(emp.getPf());
        	existingPayslip.setLoanRepayment(emp.getLoanRepayment());
        	existingPayslip.setEarlyLeavingFine(emp.getEarlyLeavingFine());
        	existingPayslip.setLateComingFine(emp.getLateComingFine());
        	existingPayslip.setOtherDeduction(emp.getOtherDeductions());
        	existingPayslip.setNoOfDaysPresent((int)days);
        	existingPayslip.setNoOfDaysAbsent((int)absent);
        	 double totaldeduction=emp.getLoanRepayment()+emp.getEarlyLeavingFine()+emp.getLateComingFine()+emp.getOtherDeductions()+emp.getTax()+emp.getPf();

        	 existingPayslip.setTotalDeduction(totaldeduction);

        	 double totalpayment=amount+halfDayAmount+emp.getBonus()+emp.getOtherEarnings()+emp.getOverTime()+emp.getIncentive();

        	 double netpay=totalpayment-totaldeduction;

        	 existingPayslip.setTotalDeduction(totaldeduction);
        	 existingPayslip.setTotalpay((long)totalpayment);
        	 existingPayslip.setNetPay(Math.floor(netpay));
        	 System.out.println("Net pay :"+Math.floor(netpay));
        	 payslipRepo.save(existingPayslip);
        	 return convertDto(existingPayslip);
        }
	    PaySlipEntity payslip=new PaySlipEntity();
//	    payslip.setEmployee(emp);
	    payslip.setFirstName(emp.getFirstName()+" "+emp.getLastName());
	    payslip.setLastName(emp.getLastName());
	    payslip.setOrganisation(emp.getOrganisation());
	    payslip.setEmployeeId(emp.getEmployeeId());
	    payslip.setDesignation(emp.getDesignation());
	    payslip.setEmployee(emp);
	    LocalDate generatedDate= LocalDate.of(year, month, 1);
	    payslip.setGeneratedDate(generatedDate);
	    payslip.setDateOfJoining(emp.getJoiningDate());
	    payslip.setDepartment(emp.getDepartment());


	    double bonus=emp.getBonus();
	    double otherearnings=emp.getOtherEarnings();
	    double workbasispay=emp.getWorkBasisPay();
	    double overTime=emp.getOverTime();
	    double incentive=emp.getIncentive();
	    double loanpayment=emp.getLoanRepayment();
	    double tax=emp.getTax();
	    double pf=emp.getPf();
	    double earlyleaving=emp.getEarlyLeavingFine();
	    double latecoming=emp.getLateComingFine();
	    double otherdeduction=emp.getOtherDeductions();





	    payslip.setOverTime(overTime);
	    payslip.setIncentive(incentive);
	    payslip.setTax(tax);
	    payslip.setPf(pf);
	    payslip.setLoanRepayment(loanpayment);
	    payslip.setEarlyLeavingFine(earlyleaving);
	    payslip.setLateComingFine(latecoming);
	    payslip.setOtherDeduction(otherdeduction);


	    payslip.setBankName(emp.getBankName());
	    System.out.print("Bank Name :"+ emp.getBankName() );
	    payslip.setAccountNo(emp.getBankAccount());
	    
	    System.out.print("Bank Account :"+ emp.getBankAccount());
	    payslip.setPanNo(emp.getPanNumber());
	    payslip.setContactNumber1(emp.getContactNumber1());
	    payslip.setUanNo(emp.getEmployeeId());
	    payslip.setNoOfDaysPresent((int)days);
	    payslip.setNoOfDaysAbsent((int)absent);

	    double totaldeduction=loanpayment+earlyleaving+latecoming+otherdeduction+tax+pf;
	    double totalpayment=amount+halfDayAmount+bonus+otherearnings+overTime+incentive;
	    System.out.println("total amount :"+totalpayment);
	    double basicSalary=totalpayment*50/100;

	    System.out.println("basic salary amount :"+basicSalary);
	    double hra = totalpayment*35/100;
	    double specialAllowance=totalpayment*15/100;
	    payslip.setBonus(Math.floor(specialAllowance));
	    payslip.setHRA((long)hra);
	    payslip.setDra(0);
	    payslip.setBasicSalary((long)basicSalary);
//	    payslip.setOtherEarnings(others);
	    double netpay=totalpayment-totaldeduction;
	    payslip.setTotalDeduction(totaldeduction);
	    payslip.setTotalpay(Math.floor(totalpayment));
	    payslip.setNetPay(Math.floor(netpay));


	    PaySlipEntity pay = payslipRepo.save(payslip);

	    return convertDto(pay);



	}


	public Dto getPaySlipByMonthForManager(String managerId, int month, int year) {

		Managers manager = managerRepo.findByEmployeeId(managerId).orElse(null);
		if (manager == null) {
			throw new RuntimeException("Manager not found with ID: " + managerId);
		}

		PaySlipEntity existingPayslip =
				payslipRepo.findByManagerIdAndGeneratedDateMonthAndYear(managerId, month, year);

		double ctc = manager.getCurrentCtc();
		double numericCtc = ctc;

		long noOfPresentDays = attendanceService.countAttendanceByMonthAndYearPresentForManager(manager, year, month);
		long noOfHalfDays = attendanceService.countHalfDaysAttendanceForManager(manager.getmId(), year, month);
		long fullDays = noOfHalfDays / 2;
		long remainingHalfDay = noOfHalfDays % 2;
		long noOfAbsentDays = leaveService.calculateTotalLeaveDaysForManager(manager, year, month);

		long noOfDaysInMonth = (long) getDaysInMonth(year, month);
		long noOfSundays = (long) getNumberOfSundaysUpToCurrentDate(year, month);
		long noOfHolidays = (long) getNumberOfHolidaysUptoCurrentDate(year, month);
		long sickPaid = (long) getSickPaid(manager, year, month);

		long paidLeave = sickPaid >= 1 ? 1 : 0;

		long actualPresent = noOfPresentDays + fullDays + noOfHolidays + noOfSundays;
		noOfPresentDays += noOfSundays + noOfHolidays + paidLeave;

		long days = noOfPresentDays + fullDays;
		double monthSalary = numericCtc / 12;
		double perDaySalary = monthSalary / noOfDaysInMonth;
		double halfDayAmount = remainingHalfDay * (perDaySalary / 2);
		double amount = perDaySalary * days;
		long absent = noOfDaysInMonth - actualPresent;

		if (existingPayslip != null) {
			existingPayslip.setBonus(existingPayslip.getBonus());
			existingPayslip.setOverTime(manager.getOverTime());
			existingPayslip.setIncentive(manager.getIncentive());
			existingPayslip.setTax(manager.getTax());
			existingPayslip.setPf(manager.getPf());
			existingPayslip.setLoanRepayment(manager.getLoanRepayment());
			existingPayslip.setEarlyLeavingFine(manager.getEarlyLeavingFine());
			existingPayslip.setLateComingFine(manager.getLateComingFine());
			existingPayslip.setOtherDeduction(manager.getOtherDeductions());
			existingPayslip.setNoOfDaysPresent((int) days);
			existingPayslip.setNoOfDaysAbsent((int) absent);

			double totalDeduction = manager.getLoanRepayment() + manager.getEarlyLeavingFine() +
					manager.getLateComingFine() + manager.getOtherDeductions() +
					manager.getTax() + manager.getPf();

			double totalPayment = amount + halfDayAmount + manager.getBonus() + manager.getOtherEarnings() +
					manager.getOverTime() + manager.getIncentive();

			double netpay = totalPayment - totalDeduction;

			existingPayslip.setTotalDeduction(totalDeduction);
			existingPayslip.setTotalpay(Math.floor(totalPayment));
			existingPayslip.setNetPay(Math.floor(netpay));
			
			existingPayslip.setBankName(manager.getBankName());
			existingPayslip.setAccountNo(manager.getBankAccount());
			
			System.out.println("total payment : "+ totalPayment);
			payslipRepo.save(existingPayslip);
			return convertDtoManager(existingPayslip);
		}

		PaySlipEntity payslip = new PaySlipEntity();
		payslip.setFirstName(manager.getFirstName() + " " + manager.getLastName());
		payslip.setOrganisation(manager.getOrganisation());
		payslip.setEmployeeId(manager.getEmployeeId());
		payslip.setDesignation(manager.getDesignation());
		payslip.setGeneratedDate(LocalDate.of(year, month, 1));
		payslip.setDateOfJoining(manager.getJoiningDate());
		payslip.setDepartment(manager.getDepartment());

		payslip.setOverTime(manager.getOverTime());
		payslip.setIncentive(manager.getIncentive());
		payslip.setTax(manager.getTax());
		payslip.setPf(manager.getPf());
		payslip.setLoanRepayment(manager.getLoanRepayment());
		payslip.setEarlyLeavingFine(manager.getEarlyLeavingFine());
		payslip.setLateComingFine(manager.getLateComingFine());
		payslip.setOtherDeduction(manager.getOtherDeductions());

		payslip.setBankName(manager.getBankName());
		payslip.setAccountNo(manager.getBankAccount());
		payslip.setPanNo(manager.getPanNumber());
		payslip.setContactNumber1(manager.getContactNumber1());
		payslip.setUanNo(manager.getUan());
		payslip.setNoOfDaysPresent((int) days);
		payslip.setNoOfDaysAbsent((int) absent);

		double totalDeduction = manager.getLoanRepayment() + manager.getEarlyLeavingFine() +
				manager.getLateComingFine() + manager.getOtherDeductions() +
				manager.getTax() + manager.getPf();

		double totalPayment = amount + halfDayAmount + manager.getBonus() +
				manager.getOtherEarnings() + manager.getOverTime() + manager.getIncentive();

		double basicSalary = totalPayment * 0.50;
		System.out.println("total payment : "+totalPayment);
		double hra = totalPayment * 0.35;
		System.out.println("hra payment : "+hra);
		double specialAllowance = totalPayment * 0.15;
		System.out.println("specialAllowance payment : "+specialAllowance);
		payslip.setBonus(Math.floor(specialAllowance));
		payslip.setHRA((long) hra);
		payslip.setBasicSalary((long) basicSalary);
		payslip.setDra(0);

		double netpay = totalPayment - totalDeduction;
		payslip.setTotalDeduction(totalDeduction);
		payslip.setTotalpay(Math.floor(totalPayment));
		payslip.setNetPay(Math.floor(netpay));

		PaySlipEntity saved = payslipRepo.save(payslip);
		return convertDtoManager(saved);
	}


	private double calculateManagerDeductions(Managers manager) {
		return manager.getLoanRepayment() + manager.getEarlyLeavingFine() +
				manager.getLateComingFine() + manager.getOtherDeductions() +
				manager.getTax() + manager.getPf();
	}


	public List<HolidayCalender> getHolidays() {
        return holidayRepo.findAll();
    }

	//////////  to show the payslip preview  ////////////

	public List<PaySlipDto> getPaySlipByMonthPreview(int month, int year, long orgId) {
	    // Fetch the organisation entity
	    OrganisationEntity org = orgRepo.findById(orgId).orElse(null);

	    if (org == null) {
	        throw new IllegalArgumentException("Organisation not found");
	    }

	    // Fetch payslips filtered by month, year, and organisation
	    List<PaySlipEntity> existingPayslips = payslipRepo.findByGeneratedDateMonthAndYearAndOrganisation(month, year, org);

	    // Convert and return the list of DTOs
	    return convertToDto(existingPayslips);
	}

	private List<PaySlipDto> convertToDto(List<PaySlipEntity> paySlipEntities) {
	    List<PaySlipDto> paySlipDtos = new ArrayList<>();

	    for (PaySlipEntity entity : paySlipEntities) {
	        PaySlipDto dto = new PaySlipDto();

	        // Map fields from PaySlipEntity to PaySlipDto
	        EmployeeRegEntity employee = employeeRepo.findByEmployeeId(entity.getEmployeeId()).orElse(null);
	        dto.setId(entity.getId());
	        dto.setEmployeeId(entity.getEmployeeId());
	        dto.setFirstName(entity.getFirstName());
	        dto.setLastName(entity.getLastName());
	        dto.setProfilePic(employee.getProfilePic());
	        dto.setContactNumber1(entity.getContactNumber1());
	        dto.setDesignation(entity.getDesignation());
	        dto.setDateOfJoining(entity.getDateOfJoining());
	        dto.setNoOfDaysPresent(entity.getNoOfDaysPresent());
	        dto.setDepartment(entity.getDepartment());
	        dto.setBankName(entity.getBankName());
	        dto.setAccountNo(entity.getAccountNo());
	        dto.setPanNo(entity.getPanNo());
	        dto.setUanNo(entity.getUanNo());
	        dto.setNoOfDaysAbsent(entity.getNoOfDaysAbsent());
	        dto.setTotalpay(entity.getTotalpay());
	        dto.setBasicSalary(entity.getBasicSalary());
	        dto.setBonus(entity.getBonus());
	        dto.setOtherEarnings(entity.getOtherEarnings());
	        dto.setHRA(entity.getHRA());
	        dto.setDra(entity.getDra());
	        dto.setOverTime(entity.getOverTime());
	        dto.setIncentive(entity.getIncentive());
	        dto.setTax(entity.getTax());
	        dto.setPf(entity.getPf());
	        dto.setLoanRepayment(entity.getLoanRepayment());
	        dto.setEarlyLeavingFine(entity.getEarlyLeavingFine());
	        dto.setLateComingFine(entity.getLateComingFine());
	        dto.setOtherDeduction(entity.getOtherDeduction());
	        dto.setTotalDeduction(entity.getTotalDeduction());
	        dto.setNetPay(entity.getNetPay());
	        dto.setGeneratedDate(entity.getGeneratedDate());

	        paySlipDtos.add(dto);
	    }

	    return paySlipDtos;
	}



	private Dto convertDto(PaySlipEntity entity) {
		Dto dto = new Dto();

		EmployeeRegEntity employee = employeeRepo.findByEmployeeId(entity.getEmployeeId()).orElse(null);

		dto.setId(entity.getId());
		dto.setEmployeeId(entity.getEmployeeId());
		dto.setFirstName(entity.getFirstName());
		dto.setLastName(entity.getLastName());

		if (employee != null) {
			if (employee.getProfilePic() != null) {
				dto.setProfilePic(employee.getProfilePic());
			}

			if (employee.getOrganisation() != null) {
				dto.setCompanyAddress(employee.getOrganisation().getCompanyAddress());
				dto.setCompanyLogo(employee.getOrganisation().getCompanyLogo());
				dto.setCompanyName(employee.getOrganisation().getCompanyName());
				dto.setCity(employee.getOrganisation().getCity());
				dto.setCompanyStamp(employee.getOrganisation().getCompanyStamp());
				dto.setState(employee.getOrganisation().getState());
				dto.setPincode(employee.getOrganisation().getPincode());
				dto.setPrimaryContact(employee.getOrganisation().getPrimaryContact());
				dto.setGstIn(employee.getOrganisation().getGstIn());
			}
		}

		dto.setContactNumber1(entity.getContactNumber1());
		dto.setDesignation(entity.getDesignation());
		dto.setDateOfJoining(entity.getDateOfJoining());
		dto.setNoOfDaysPresent(entity.getNoOfDaysPresent());
		dto.setDepartment(entity.getDepartment());
		if(employee != null) {
		dto.setBankName(employee.getBankName());
		System.out.println("inner BankName : "+employee.getBankName());
		}
		if(employee != null) {
		dto.setAccountNo(employee.getBankAccount());
		System.out.println("inner bankAccount : "+employee.getBankAccount());
		}
		dto.setPanNo(entity.getPanNo());
		dto.setUanNo(entity.getUanNo());
		dto.setNoOfDaysAbsent(entity.getNoOfDaysAbsent());
		dto.setTotalpay(entity.getTotalpay());
		dto.setBasicSalary(entity.getBasicSalary());
		dto.setBonus(entity.getBonus());
		dto.setOtherEarnings(entity.getOtherEarnings());
		dto.setHRA(entity.getHRA());
		dto.setDra(entity.getDra());
		dto.setOverTime(entity.getOverTime());
		dto.setIncentive(entity.getIncentive());
		dto.setTax(entity.getTax());
		dto.setPf(entity.getPf());
		dto.setLoanRepayment(entity.getLoanRepayment());
		dto.setEarlyLeavingFine(entity.getEarlyLeavingFine());
		dto.setLateComingFine(entity.getLateComingFine());
		dto.setOtherDeduction(entity.getOtherDeduction());
		dto.setTotalDeduction(entity.getTotalDeduction());
		dto.setNetPay(entity.getNetPay());
		dto.setGeneratedDate(entity.getGeneratedDate());

		return dto;
	}

	private Dto convertDtoManager(PaySlipEntity entity) {
		Dto dto = new Dto();

		Managers manager = managerRepo.findByEmployeeId(entity.getEmployeeId()).orElse(null);

		dto.setId(entity.getId());
		dto.setEmployeeId(entity.getEmployeeId());
		dto.setFirstName(entity.getFirstName());
		dto.setLastName(entity.getLastName());

		if (manager != null) {
			if (manager.getProfilePic() != null) {
				dto.setProfilePic(manager.getProfilePic());
			}

			if (manager.getOrganisation() != null) {
				dto.setCompanyAddress(manager.getOrganisation().getCompanyAddress());
				dto.setCompanyLogo(manager.getOrganisation().getCompanyLogo());
				dto.setCompanyName(manager.getOrganisation().getCompanyName());
				dto.setCity(manager.getOrganisation().getCity());
				dto.setCompanyStamp(manager.getOrganisation().getCompanyStamp());
				dto.setState(manager.getOrganisation().getState());
				dto.setPincode(manager.getOrganisation().getPincode());
				dto.setPrimaryContact(manager.getOrganisation().getPrimaryContact());
				dto.setGstIn(manager.getOrganisation().getGstIn());
			}
		}

		dto.setContactNumber1(entity.getContactNumber1());
		dto.setDesignation(entity.getDesignation());
		dto.setDateOfJoining(entity.getDateOfJoining());
		dto.setNoOfDaysPresent(entity.getNoOfDaysPresent());
		dto.setDepartment(entity.getDepartment());
		dto.setBankName(entity.getBankName());
		dto.setAccountNo(entity.getAccountNo());
		dto.setPanNo(entity.getPanNo());
		dto.setUanNo(entity.getUanNo());
		dto.setNoOfDaysAbsent(entity.getNoOfDaysAbsent());
		dto.setTotalpay(entity.getTotalpay());
		dto.setBasicSalary(entity.getBasicSalary());
		dto.setBonus(entity.getBonus());
		dto.setOtherEarnings(entity.getOtherEarnings());
		dto.setHRA(entity.getHRA());
		dto.setDra(entity.getDra());
		dto.setOverTime(entity.getOverTime());
		dto.setIncentive(entity.getIncentive());
		dto.setTax(entity.getTax());
		dto.setPf(entity.getPf());
		dto.setLoanRepayment(entity.getLoanRepayment());
		dto.setEarlyLeavingFine(entity.getEarlyLeavingFine());
		dto.setLateComingFine(entity.getLateComingFine());
		dto.setOtherDeduction(entity.getOtherDeduction());
		dto.setTotalDeduction(entity.getTotalDeduction());
		dto.setNetPay(entity.getNetPay());
		dto.setGeneratedDate(entity.getGeneratedDate());
		dto.setBankName(entity.getBankName());
		dto.setAccountNo(entity.getAccountNo());

		return dto;
	}




     //////////////    save the payslip   ///////////////

//	public PaySlipEntity savePaySlipPdf(String employeeId, int month, MultipartFile paySlipPdf) throws IOException {
//		PaySlipEntity pdf=payslipRepo.findByEmployeeId(employeeId);
//		pdf.setPaySlipPdf(paySlipPdf.getBytes());
//		return payslipRepo.save(pdf);
//	}




}