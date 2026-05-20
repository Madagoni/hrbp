package com.example.Hr.Hrbp.PaySlip;

import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntity;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class PayslipSchedulerService {
    @Autowired
    private PaySlipService payslipService;
    
    @Autowired
    private EmployeeRegRepository employeeRepo;

  

    // Schedule to run at 6 PM on the last day of every month
    @Scheduled(cron = "0 0 18 L * ?")
    public void generatePayslipsForAllEmployees() {
        LocalDate today = LocalDate.now();
        int month = today.getMonthValue();
        int year = today.getYear();

        System.out.println("Generating payslips for month: " + month + " and year: " + year);

        List<EmployeeRegEntity> employees = employeeRepo.findAll();
        for (EmployeeRegEntity employee : employees) {
            try {
                payslipService.getPaySlipByMonth(employee.getEmployeeId(), month, year);
                System.out.println("Payslip generated for Employee ID: " + employee.getEmployeeId());
            } catch (Exception e) {
                System.err.println("Error generating payslip for Employee ID: " + employee.getEmployeeId() + " - " + e.getMessage());
            }
        }
    }
}