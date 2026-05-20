package com.example.Hr.Hrbp.LeaveRequest;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntity;
import com.example.Hr.Hrbp.Managers.ManagerRepo;
import com.example.Hr.Hrbp.Managers.Managers;

import jakarta.persistence.EntityNotFoundException;

@RestController
@RequestMapping("api/leave")
public class LeaveRequestController {

	@Autowired
	private LeaveRequestService leaveRequestService;

	@Autowired
	private ManagerRepo managerRepo;

	// Request Leave
	@PostMapping("/requestLeave/{employee}")
	public ResponseEntity<String> requestLeave(@PathVariable EmployeeRegEntity employee,
			@RequestParam("employeeId") String employeeId, @RequestParam LocalDate startDate,
			@RequestParam LocalDate endDate, @RequestParam String leaveType, @RequestParam String reason,
			@RequestParam(required = false) MultipartFile image) throws IOException {

		try {
			leaveRequestService.requestLeave(employee, employeeId, startDate, endDate, leaveType, reason, image);
			return ResponseEntity.ok("Leave request submitted successfully");
		} catch (EntityNotFoundException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Employee ID not present");
		}
	}

//    // Get Leave Requests by Employee and Date
	@GetMapping("/leaveRequestsBy/{employee}")
	public ResponseEntity<List<LeaveRequestDTO>> getLeaveRequestsByEmployeeAndDate(
			@PathVariable EmployeeRegEntity employee, @RequestParam LocalDate startDate) {
		List<LeaveRequestDTO> leaveRequests = leaveRequestService.getLeaveRequestsByEmployeeAndDate(employee,
				startDate);
		return ResponseEntity.ok(leaveRequests);
	}

	// Get All Leave Requests by Employee
	@GetMapping("/allLeaveRequestsBy/{employeeId}")
	public ResponseEntity<List<LeaveRequestDTO>> getAllLeaveRequestsByEmployee(
			@PathVariable String employeeId) {
		List<LeaveRequestDTO> leaveRequests = leaveRequestService.getAllLeaveRequestsByEmployee(employeeId);
		return ResponseEntity.ok(leaveRequests);
	}

	// Get Leave Requests by Employee and Year
	@GetMapping("/leaveRequestsBy/{employee}/{year}")
	public ResponseEntity<List<LeaveRequestDTO>> getLeaveRequestsByEmployeeAndYear(
			@PathVariable EmployeeRegEntity employee, @PathVariable int year) {
		List<LeaveRequestDTO> leaveRequests = leaveRequestService.getLeaveRequestsByEmployeeAndYear(employee, year);
		return ResponseEntity.ok(leaveRequests);
	}

	// Get Leave Requests by Employee, Year, and Month
	@GetMapping("/leaveRequestsBy/{employee}/{year}/{month}")
	public ResponseEntity<List<LeaveRequestDTO>> getLeaveRequestsByEmployeeAndYearAndMonth(
			@PathVariable EmployeeRegEntity employee, @PathVariable int year, @PathVariable int month) {
		List<LeaveRequestDTO> leaveRequests = leaveRequestService.getLeaveRequestsByEmployeeAndYearAndMonth(employee,
				year, month);
		return ResponseEntity.ok(leaveRequests);
	}

/////////////////////////////////Get All Employees//////////////////////
	// Get Leave Requests by Month and Year
	@GetMapping("/leaveRequestsByMonthAndYear")
	public ResponseEntity<List<LeaveRequestDTO>> getLeaveRequestsByMonthAndYear(@RequestParam int year,
			@RequestParam int month) {
		List<LeaveRequestDTO> leaveRequests = leaveRequestService.getLeaveRequestsByMonthAndYear(year, month);
		return ResponseEntity.ok(leaveRequests);
	}

//
	// Get Leave Requests by Year
	@GetMapping("/leaveRequestsByYear")
	public ResponseEntity<List<LeaveRequestDTO>> getLeaveRequestsByYear(@RequestParam int year) {
		List<LeaveRequestDTO> leaveRequests = leaveRequestService.getLeaveRequestsByYear(year);
		return ResponseEntity.ok(leaveRequests);
	}

//
	// Get Leave Requests by Date
	@GetMapping("/leaveRequestsByDate")
	public ResponseEntity<List<LeaveRequestDTO>> getLeaveRequestsByDate(@RequestParam LocalDate startDate) {
		List<LeaveRequestDTO> leaveRequests = leaveRequestService.getLeaveRequestsByDate(startDate);
		return ResponseEntity.ok(leaveRequests);
	}

//
	// Get All Leave Requests
	@GetMapping("/allLeaveRequests/{orgId}")
	public ResponseEntity<List<LeaveRequestDTO>> getAllLeaveRequests(@PathVariable long orgId) {
		List<LeaveRequestDTO> leaveRequests = leaveRequestService.getAllLeaveRequests(orgId);
		return ResponseEntity.ok(leaveRequests);
	}

	// Get All Leave Requests Based on Manager
	@GetMapping("/allLeaveRequestsBasedOnManager/{orgId}/{mId}")
	public ResponseEntity<List<LeaveRequestDTO>> getAllLeaveRequestsBasedOnManager(@PathVariable long orgId,
			@PathVariable long mId) {

		Managers manager = managerRepo.findById(mId).orElse(null);
		if (manager == null) {
			return ResponseEntity.notFound().build();
		}

		List<LeaveRequestDTO> leaveRequests = leaveRequestService.getAllLeaveRequestsBasedOnManager(orgId, manager);
		return ResponseEntity.ok(leaveRequests);
	}

	// Get Leave Requests with Status Pending
	@GetMapping("pendingRequests")
	public List<LeaveRequestDTO> getAllLeaves() {
		return leaveRequestService.getAllRequestByStatus();
	}

	// Get Count of Pending Leave Requests
	@GetMapping("/pendingLeaveRequestsCount")
	public ResponseEntity<Long> getPendingLeaveRequestsCount() {
		Long count = leaveRequestService.getPendingLeaveRequestsCount();
		return ResponseEntity.ok(count);
	}

	// Update Leave Request by User
	@PutMapping("/user/employeeId/{LrId}")
	public ResponseEntity<LeaveRequestDTO> updateByUser(@PathVariable("LrId") long LrId,
			@RequestParam(required = false) LocalDate startDate, @RequestParam(required = false) LocalDate endDate,
			@RequestParam(required = false) String leaveType, @RequestParam(required = false) String reason,
			@RequestParam(required = false) MultipartFile image) throws IOException {
		try {
			LeaveRequestDTO updatedUserLeave = leaveRequestService.updateByUser(LrId, startDate, endDate, leaveType,
					reason, image);
			return ResponseEntity.ok(updatedUserLeave);
		} catch (Exception e) {
			e.printStackTrace(); // Log the stack trace
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
		}
	}

	// Update Leave Request by Admin
	@PutMapping("/admin/employeeId/{lrId}")
	public ResponseEntity<String> updateLeaveRequestByAdmin(@PathVariable long lrId,
			@RequestBody LeaveRequestEntity leaveRequest) {

		leaveRequest.setLrId(lrId);
		leaveRequestService.updateLeaveRequestByAdmin(lrId, leaveRequest);
		return ResponseEntity.ok("Leave request updated successfully");
	}


	// Delete Leave Request
	@DeleteMapping("/deleteLeaveRequest/{lrId}")
	public ResponseEntity<String> deleteLeaveRequest(@PathVariable long lrId) {
		leaveRequestService.deleteLeaveRequest(lrId);
		return ResponseEntity.ok("Leave request deleted successfully");
	}

	///////////////////////// Counts//////////////////////////
	@GetMapping("/count/leaves/{date}")
	public long countLeavesOnDate(@PathVariable("date") LocalDate date) {
		return leaveRequestService.countLeavesOnDate(date);
	}

	/////////////////// employee monthly leaves count if approved
	/////////////////// days///////////////////
	@GetMapping("/approvedLeaveDaysByEmployee/{employee}/{year}/{month}")
	public ResponseEntity<Integer> getApprovedLeaveDaysByEmployeeAndMonthAndYear(
			@PathVariable EmployeeRegEntity employee, @RequestParam int year, @RequestParam int month) {
		int totalDays = leaveRequestService.countApprovedLeaveDaysByEmployeeAndMonthAndYear(employee, year, month);
		return ResponseEntity.ok(totalDays);
	}

	@GetMapping("/approvedLeaveDaysByEmployee/{employee}/{year}/{month}/{leaveType}")
	public ResponseEntity<Integer> getApprovedLeaveDaysByEmployeeAndMonthAndYearAndLeaveType(
			@PathVariable EmployeeRegEntity employee, @PathVariable int year, @PathVariable int month,
			@PathVariable String leaveType) {
		int totalDays = leaveRequestService.countApprovedLeaveDaysByEmployeeAndMonthAndYearAndLeaveType(employee, year,
				month, leaveType);
		return ResponseEntity.ok(totalDays);
	}

	// Count specific type of leaves(sick , causal, half-day count) for a specific
	// employee in a given month

	@GetMapping("/total-leave-days/{employee}")
	public long getTotalLeaveDays(@PathVariable EmployeeRegEntity employee, @PathVariable int year,
			@PathVariable int month) {
		return leaveRequestService.calculateTotalLeaveDays(employee, year, month);
	}

	@GetMapping("/total-leavetype-days/{employee}")
	public long getTotalLeaveDays(@PathVariable EmployeeRegEntity employee, @RequestParam String leaveType,
			@RequestParam int year, @RequestParam int month) {
		return leaveRequestService.calculateTotalLeaveTypeDays(employee, leaveType, year, month);
	}

	@PatchMapping("/admin/update/custom/employeeId/{lrId}")
	public String updateLeaveRequestByAdminCustom(@PathVariable long lrId, @RequestParam LocalDate startDate,
			@RequestParam LocalDate endDate, @RequestParam int noOfDays, @RequestParam String reason,
			@RequestParam String status) {

		return leaveRequestService.updateCustom(lrId, startDate, endDate, noOfDays, reason, status);
	}



}
