package com.example.Hr.Hrbp.PaySlip;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController

@RequestMapping(value="api/payslip")
public class PaySlipController {
	
	@Autowired
	private PaySlipService payslipService;

	
//	@PostMapping("/save/{employeeId}")
//	public PaySlipEntity addPaySlipById(@PathVariable String employeeId) {
//		return payslipService.savePaySlipById(employeeId);
//	}
	
	
	/////////////// to save the payslip //////////////
//	@PutMapping("/save/{employeeId}")
//	public PaySlipEntity savePaySlip(@PathVariable String employeeId,@RequestParam int month,@RequestParam MultipartFile paySlipPdf) throws IOException {
//		
//		
//		return payslipService.savePaySlipPdf(employeeId,month,paySlipPdf);
//	}
//	
	
	///////////////  details to assign values in payslip  /////////
	@GetMapping("/getPayslip/{employeeId}/{month}/{year}")
	public Dto getPayslipById(@PathVariable String employeeId,@PathVariable int month,@PathVariable int year) {
		 return payslipService.getPaySlipByMonth(employeeId,month,year);
	}


	@GetMapping("/getManagerPayslip/{managerId}/{month}/{year}")
	public Dto getManagerPayslip(
			@PathVariable String managerId,
			@PathVariable int month,
			@PathVariable int year) {
		return payslipService.getPaySlipByMonthForManager(managerId, month, year);
	}




	///////////////////  to show the payslip saved in that month  //////////////
	@GetMapping("/getPayslipById/preview/{month}/{year}/{orgId}")
	public List<PaySlipDto> getPayslipByIdPreview(@PathVariable int month,@PathVariable int year,@PathVariable long orgId) {
		return payslipService.getPaySlipByMonthPreview(month,year,orgId);
	}
	
	
	@GetMapping("/getPayslipById/preview/{month}/{year}/{period}/{orgId}")
	public List<PaySlipDto> getPayslipByIdPreview(
			@PathVariable int month,
			@PathVariable int year,
			@PathVariable String period,
			@PathVariable long orgId) {
		switch(period.toLowerCase()) {
			case "lastmonth":
				return getPayslipForLastMonth(month, year,orgId);
			case "quarterly":
				return getPayslipForQuarterly(month, year,orgId);
			default:
				return payslipService.getPaySlipByMonthPreview(month, year,orgId);
		}
	}

	// Method to get payslip for the last month
	private List<PaySlipDto> getPayslipForLastMonth(int month, int year,long orgId) {
		int lastMonth = (month == 1) ? 12 : month - 1;
		int lastMonthYear = (month == 1) ? year - 1 : year;

		return payslipService.getPaySlipByMonthPreview(lastMonth, lastMonthYear,orgId);
	}

	// Method to get payslip for the quarterly period
	private List<PaySlipDto> getPayslipForQuarterly(int month, int year,long orgId) {
		int startMonth = 0;
		int endMonth = 0;

		if (month >= 1 && month <= 3) {
			startMonth = 1;
			endMonth = 3;
		} else if (month >= 4 && month <= 6) {
			startMonth = 4;
			endMonth = 6;
		} else if (month >= 7 && month <= 9) {
			startMonth = 7;
			endMonth = 9;
		} else if (month >= 10 && month <= 12) {
			startMonth = 10;
			endMonth = 12;
		}

		List<PaySlipDto> quarterlyPayslips = new ArrayList<>();
		for (int m = startMonth; m <= endMonth; m++) {
			quarterlyPayslips.addAll(payslipService.getPaySlipByMonthPreview(m, year,orgId));
		}

		return quarterlyPayslips;
	}
	
	

}
