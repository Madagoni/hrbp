package com.example.Hr.Hrbp.LeaveRequest;

import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntity;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegRepository;
import com.example.Hr.Hrbp.Managers.ManagerRepo;
import com.example.Hr.Hrbp.Managers.Managers;
import com.example.Hr.Hrbp.Organisation.OrganisationEntity;
import com.example.Hr.Hrbp.Organisation.OrganisationRepository;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

@Service
public class LeaveRequestService {

	@Autowired
	private LeaveRequestRepository leaveRequestRepo;
	@Autowired
	private OrganisationRepository orgRepo;
	@Autowired
	private ManagerRepo managerRepo;

	// Leave Request from Employee
	@Autowired
	private EmployeeRegRepository employeeRepo; // Ensure you have this repository defined

	public LeaveRequestEntity requestLeave(EmployeeRegEntity employee, String employeeId, LocalDate startDate,
			LocalDate endDate, String leaveType, String reason, MultipartFile image)
			throws EntityNotFoundException, IOException {
		// Fetch employee entity by ID
		EmployeeRegEntity emp = employeeRepo.findByEmployeeId(employeeId).orElse(null);
		Managers manager = managerRepo.findByEmployeeId(employeeId).orElse(null);		
				
		
		if (emp == null && manager == null) {
		    throw new RuntimeException("Employee or Manager with given employeeId not found");
		}
		
		

		long noOfDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;
		int no = (int) noOfDays;
		// Set the calculated values
		LeaveRequestEntity leaveRequest = new LeaveRequestEntity();
		
		if(emp != null) {
			leaveRequest.setManagers(emp.getManager());
			leaveRequest.setOrganisation(employee.getOrganisation());
		}
		if(manager != null) {
			leaveRequest.setManagers(manager);
			leaveRequest.setOrganisation(manager.getOrganisation());
		}
		leaveRequest.setEmployee(employee);
		leaveRequest.setEmployeeId(employeeId);
		leaveRequest.setStartDate(startDate);
		leaveRequest.setEndDate(endDate);
		leaveRequest.setLeaveType(leaveType);
		leaveRequest.setReason(reason);
		
		if (image != null) {
			leaveRequest.setImage(image.getBytes());
		}
		leaveRequest.setNoOfDays(no);
		leaveRequest.setStatus("pending");

		// Save and return the leave request
		return leaveRequestRepo.save(leaveRequest);
	}

	// Admin approval status of leave request

	public Optional<LeaveRequestEntity> getByLeaveRequest(long lrId) {
		return leaveRequestRepo.findById(lrId);
	}

	/////////////////////////// Get By ID////////////////////////////////
	// Get leave requests by employee and date

	public List<LeaveRequestDTO> getLeaveRequestsByEmployeeAndDate(EmployeeRegEntity employee, LocalDate date) {
		List<LeaveRequestEntity> leaves = leaveRequestRepo.findByEmployeeAndStartDate(employee, date);
		return convertToDto(leaves);
	}

	private List<LeaveRequestDTO> convertToDto(List<LeaveRequestEntity> leaveEntities) {
		return leaveEntities.stream().map(leave -> {
			LeaveRequestDTO dto = new LeaveRequestDTO();
			dto.setLrId(leave.getLrId());
			dto.setEmployeeId(leave.getEmployee().getEmployeeId());
			dto.setStartDate(leave.getStartDate());
			dto.setEndDate(leave.getEndDate());
			dto.setNoOfDays(leave.getNoOfDays());
			dto.setLeaveType(leave.getLeaveType());
			dto.setReason(leave.getReason());
			dto.setStatus(leave.getStatus());
			return dto;
		}).collect(Collectors.toList());
	}

	// Get all leave requests by employee

	public List<LeaveRequestDTO> getAllLeaveRequestsByEmployee(String employee) {
		List<LeaveRequestEntity> leaves = leaveRequestRepo.findByEmployeeId(employee);
		return convertToDto(leaves);
	}

	// Get leave requests by employee and year

	public List<LeaveRequestDTO> getLeaveRequestsByEmployeeAndYear(EmployeeRegEntity employee, int year) {
		List<LeaveRequestEntity> leaves = leaveRequestRepo.findByEmployeeAndYear(employee, year);
		return convertToDto(leaves);
	}

	// Get leave requests by employee, month, and year

	public List<LeaveRequestDTO> getLeaveRequestsByEmployeeAndYearAndMonth(EmployeeRegEntity employee, int year,
			int month) {
		List<LeaveRequestEntity> leaves = leaveRequestRepo.findByEmployeeAndYearAndMonthAndStatus(employee, year, month,
				"approved");
		return convertToDto(leaves);
	}

	public List<LeaveRequestEntity> getsLeaveRequestsByEmployeeAndYearAndMonth(EmployeeRegEntity employee, int year,
			int month) {
		return leaveRequestRepo.findByEmployeeAndYearAndMonthAndStatus(employee, year, month, "approved");

	}
	public List<LeaveRequestEntity> getsLeaveRequestsByManagerAndYearAndMonth(Managers manager, int year, int month) {
		return leaveRequestRepo.findByManagerAndYearAndMonthAndStatus(manager, year, month, "approved");
	}



//    ////////////////////////////////Get All//////////////////////////////////////////////
	// Get all leave requests

	public List<LeaveRequestDTO> getAllLeaveRequests(long orgId) {
		OrganisationEntity org = orgRepo.findById(orgId).orElse(null);
		List<LeaveRequestEntity> leaveRequests = leaveRequestRepo.findAllByOrganisation(org);
		return leaveRequests.stream().map(this::convertToDTO).collect(Collectors.toList());
	}

	public List<LeaveRequestDTO> getAllLeaveRequestsBasedOnManager(long orgId, Managers managers) {
		OrganisationEntity org = orgRepo.findById(orgId).orElse(null);

		List<LeaveRequestEntity> leaveRequests = leaveRequestRepo.findAllByOrganisationAndManagers(org, managers);
		return leaveRequests.stream().map(this::convertToDTO).collect(Collectors.toList());

	}

	private LeaveRequestDTO convertToDTO(LeaveRequestEntity leaveRequest) {
		LeaveRequestDTO dto = new LeaveRequestDTO();
		dto.setLrId(leaveRequest.getLrId());
		dto.setEmployeeId(leaveRequest.getEmployeeId());
		dto.setStartDate(leaveRequest.getStartDate());
		dto.setEndDate(leaveRequest.getEndDate());
		dto.setNoOfDays(leaveRequest.getNoOfDays());
		dto.setLeaveType(leaveRequest.getLeaveType());
		dto.setReason(leaveRequest.getReason());
		dto.setStatus(leaveRequest.getStatus());
		return dto;
	}//
		// Get leave requests by month and year

	public List<LeaveRequestDTO> getLeaveRequestsByMonthAndYear(int year, int month) {
		List<LeaveRequestEntity> leaves = leaveRequestRepo.findAllByMonthAndYear(year, month);
		return convertToDto(leaves);
	}
//
	// Get leave requests by year

	public List<LeaveRequestDTO> getLeaveRequestsByYear(int year) {
		List<LeaveRequestEntity> leaves = leaveRequestRepo.findAllByYear(year);
		return convertToDto(leaves);
	}
//
	// Get leave requests by date

	public List<LeaveRequestDTO> getLeaveRequestsByDate(LocalDate date) {
		List<LeaveRequestEntity> leaves = leaveRequestRepo.findAllByDate(date);
		return convertToDto(leaves);
	}

	// Method to get leave requests with status pending

	public List<LeaveRequestDTO> getAllRequestByStatus() {
		List<LeaveRequestEntity> leaves = leaveRequestRepo.findByStatus("pending");
		return convertToDto(leaves);
	}

	// Method to get the count of pending leave requests

	public long getPendingLeaveRequestsCount() {
		return leaveRequestRepo.countByStatus("pending");
	}

	//////////////////// User Update leave request/////////////////
	@Transactional

	public LeaveRequestDTO updateByUser(long lrId, LocalDate startDate, LocalDate endDate, String leaveType,
			String reason, MultipartFile image) throws IOException {
		LeaveRequestEntity existingLeave = leaveRequestRepo.findById(lrId)
				.orElseThrow(() -> new RuntimeException("LeaveRequest not found with leaverequestId: " + lrId));

		if (startDate != null)
			existingLeave.setStartDate(startDate);
		if (endDate != null)
			existingLeave.setEndDate(endDate);
		if (leaveType != null)
			existingLeave.setLeaveType(leaveType);
		if (reason != null)
			existingLeave.setReason(reason);
		if (image != null)
			existingLeave.setImage(image.getBytes());

		// Recalculate noOfDays if startDate or endDate is changed
		if (startDate != null && endDate != null) {
			long noOfDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;
			existingLeave.setNoOfDays((int) noOfDays);
		}

		LeaveRequestEntity leave = leaveRequestRepo.save(existingLeave);
		return convert(leave);
	}

	private LeaveRequestDTO convert(LeaveRequestEntity leave) {
		LeaveRequestDTO dto = new LeaveRequestDTO();
		dto.setLrId(leave.getLrId());
		dto.setEmployeeId(leave.getEmployee().getEmployeeId()); // Assuming employee is a mapped entity
		dto.setStartDate(leave.getStartDate());
		dto.setEndDate(leave.getEndDate());
		dto.setNoOfDays(leave.getNoOfDays());
		dto.setLeaveType(leave.getLeaveType());
		dto.setReason(leave.getReason());
		dto.setStatus(leave.getStatus());
		return dto;
	}

	// Admin Update

	public LeaveRequestEntity updateLeaveRequestByAdmin(long lrId, LeaveRequestEntity leaveRequest) {
		LeaveRequestEntity existingLeave = leaveRequestRepo.findById(lrId)
				.orElseThrow(() -> new RuntimeException("LeaveRequest not found with leaverequestId: " + lrId));

		existingLeave.setStatus(leaveRequest.getStatus());
		return leaveRequestRepo.save(existingLeave);
	}

	// Delete
	public void deleteLeaveRequest(long lrId) {
		leaveRequestRepo.deleteById(lrId);
	}

	public long countLeavesOnDate(LocalDate date) {
		return leaveRequestRepo.countByDateWithinRange(date);
	}

	public int countApprovedLeaveDaysByEmployeeAndMonthAndYear(EmployeeRegEntity employee, int year, int month) {
		List<LeaveRequestEntity> approvedLeaves = leaveRequestRepo.findApprovedLeavesByEmployeeAndMonthAndYear(employee,
				year, month);
		int totalDays = 0;

		for (LeaveRequestEntity leave : approvedLeaves) {
			long days = ChronoUnit.DAYS.between(leave.getStartDate(), leave.getEndDate()) + 1;
			totalDays += (int) days;
		}

		return totalDays;
	}

	public int countApprovedLeaveDaysByEmployeeAndMonthAndYearAndLeaveType(EmployeeRegEntity employee, int year,
			int month, String leaveType) {
		List<LeaveRequestEntity> approvedLeaves = leaveRequestRepo
				.findApprovedLeavesByEmployeeAndMonthAndYearAndLeaveType(employee, year, month, leaveType);
		int totalDays = 0;

		for (LeaveRequestEntity leave : approvedLeaves) {
			long days = ChronoUnit.DAYS.between(leave.getStartDate(), leave.getEndDate()) + 1;
			totalDays += (int) days;
		}

		return totalDays;
	}

	public long calculateTotalLeaveDays(EmployeeRegEntity employee, int year, int month) {
		// Fetch the EmployeeRegEntity based on employeeId

		// Define the start and end date for the specified month and year
		YearMonth yearMonth = YearMonth.of(year, month);
		LocalDate startDate = yearMonth.atDay(1);
		LocalDate endDate = yearMonth.atEndOfMonth();

		// Calculate the total number of leave days
		return leaveRequestRepo.sumNoOfDaysByEmployeeAndDateRange(employee, startDate, endDate);
	}

	public long calculateTotalLeaveDaysForManager(Managers manager, int year, int month) {
		YearMonth yearMonth = YearMonth.of(year, month);
		LocalDate startDate = yearMonth.atDay(1);
		LocalDate endDate = yearMonth.atEndOfMonth();
		return leaveRequestRepo.sumNoOfDaysByManagerAndDateRange(manager, startDate, endDate);
	}


	public long calculateTotalLeaveTypeDays(EmployeeRegEntity employee, String leaveType, int year, int month) {
		// Fetch the EmployeeRegEntity based on employeeId
//        EmployeeRegEntity employee = employeeRepository.findById(employeeId)
//                .orElseThrow(() -> new RuntimeException("Employee not found"));

		// Define the start and end date for the specified month and year
		YearMonth yearMonth = YearMonth.of(year, month);
		LocalDate startDate = yearMonth.atDay(1);
		LocalDate endDate = yearMonth.atEndOfMonth();

		// Calculate the total number of leave days for the specified leave type
		return leaveRequestRepo.sumNoOfDaysByEmployeeAndLeaveTypeAndDateRange(employee, leaveType, startDate, endDate);
	}
	
	 public String updateCustom(long lrId, LocalDate startDate, LocalDate endDate, int noOfDays, String reason,String status) {
	        LeaveRequestEntity existingLeave = leaveRequestRepo.findById(lrId)
	                .orElseThrow(() -> new RuntimeException("LeaveRequest not found with lrId: " + lrId));

	        existingLeave.setStartDate(startDate);
	        existingLeave.setEndDate(endDate);
	        existingLeave.setNoOfDays(noOfDays);
	        existingLeave.setReason(reason);
	        existingLeave.setStatus(status);
	        leaveRequestRepo.save(existingLeave);

	        return "Leave request updated successfully!";
	    }

}