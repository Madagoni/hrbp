package com.example.Hr.Hrbp.Attendance;

import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeDTO;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntity;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntityDto;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegRepository;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegService;
import com.example.Hr.Hrbp.Managers.ManagerRepo;
import com.example.Hr.Hrbp.Managers.Managers;
import com.example.Hr.Hrbp.Organisation.OrganisationEntity;
import com.example.Hr.Hrbp.Organisation.OrganisationRepository;

@RestController
@RequestMapping(value = "api/attendance")
public class AttendanceController {

	@Autowired
	private AttendanceService attendanceService;

	@Autowired
	private AttendanceRepo attendanceRepository;

	@Autowired
	private EmployeeRegService employeeService;

	@Autowired
	private EmployeeRegRepository employeeRepo;
	@Autowired
	private AttendanceRepo attendanceRepo;
	@Autowired
	private OrganisationRepository orgRepo;

	@Autowired
	private ManagerRepo managerRepo;

	/////////// attendance ////////////////

	@PostMapping("/checkin/{employeeId}")
	public AttendanceDto checkIn(@PathVariable String employeeId, @RequestParam MultipartFile checkInPic,
			@RequestParam double inLatitude, @RequestParam double inLongitude) throws IOException {

		Optional<EmployeeRegEntity> employeeOpt = employeeRepo.findByEmployeeId(employeeId);
		if (employeeOpt.isPresent()) {
			EmployeeRegEntity employee = employeeOpt.get();
			return attendanceService.checkIn(employee, checkInPic, inLatitude, inLongitude);
		}

		Optional<Managers> managerOpt = managerRepo.findByEmployeeId(employeeId);
		if (managerOpt.isPresent()) {
			Managers manager = managerOpt.get();
			return attendanceService.checkInManager(manager, checkInPic, inLatitude, inLongitude);
		}

		// If neither found, throw error
		throw new IllegalArgumentException("No Employee or Manager found with ID: " + employeeId);
	}

	// logout
	@PutMapping("/checkout/{attendanceId}")
	public AttendanceDto checkOut(@PathVariable Long attendanceId, @RequestParam MultipartFile checkOutPic,
			@RequestParam double outLatitude, @RequestParam double outLongitude) throws IOException {
		return attendanceService.checkOut(attendanceId, checkOutPic, outLatitude, outLongitude);
	}

	@PutMapping("/check/{attendanceId}")
	public Attendance check(@PathVariable Long attendanceId, @RequestParam MultipartFile checkOutPic,
			@RequestParam double outLatitude, @RequestParam double outLongitude) throws IOException {
		LocalDate today = LocalDate.now();
		String formattedDate = today.toString();

		return attendanceRepository.findByIdAndDate(attendanceId, formattedDate);
	}

	// Time update
	@PutMapping("/time/{attendanceId}")
	public AttendanceDto updateTime(@PathVariable Long attendanceId, @RequestParam String checkIn,
			@RequestParam String checkOut) {
		return attendanceService.timeUpdate(attendanceId, checkIn, checkOut);
	}

	////////////////////// Get Date ///////////////////////////////////
	@GetMapping("/employee/{employeeId}/date/{date}")
	public AttendanceDto getAttendanceByEmployeeAndDate(@PathVariable String employeeId, @PathVariable String date) {
		EmployeeDTO employee = employeeService.getByEmployeeId(employeeId);
		return attendanceService.findByEmployeeAndDate(employee, date);
	}

	//////////// All checkin details //////////////

	@GetMapping("/employee/{employeeId}/all")
	public List<AttendanceDto> getAllAttendanceByEmployee(@PathVariable String employeeId) {
		EmployeeDTO employee = employeeService.getByEmployeeId(employeeId);
		return attendanceService.getAllAttendanceByEmployee(employee);
	}

	////////////////////// Get Year ////////////////////////////////////////////////
	@GetMapping("/employee/monthly/{employeeId}/{year}")
	public ResponseEntity<Map<Integer, List<AttendanceDto>>> getMonthlyAttendance(@PathVariable String employeeId,
			@PathVariable int year) {
		Map<Integer, List<AttendanceDto>> attendanceData = attendanceService.getMonthlyAttendance(employeeId, year);
		return ResponseEntity.ok(attendanceData);
	}

	////////////////// Get Month//////////////////////////////////////
	@GetMapping("employee/monthly/{employeeId}/{year}/{month}")
	public ResponseEntity<List<AttendanceDto>> getAttendanceForMonth(@PathVariable String employeeId, @PathVariable int year,
			@PathVariable int month) {
		List<AttendanceDto> attendanceData = attendanceService.getAttendanceByEmployeeForMonth(employeeId, year, month);
		return ResponseEntity.ok(attendanceData);
	}

	@GetMapping("employee/HalfDay/monthly/{employeeId}/{year}/{month}")
	public ResponseEntity<List<AttendanceDto>> getHalfAttendanceForMonth(@PathVariable String employeeId,
			@PathVariable int year, @PathVariable int month) {
		List<AttendanceDto> attendanceData = attendanceService.getHalfDayAttendanceByEmployeeForMonth(employeeId, year,
				month);
		return ResponseEntity.ok(attendanceData);
	}
	/////////////////////////////////////////////////////////////////////////////////////////////////////////////
	/////////////////////// Get All employees on Present///////////////

	// Fetch all employees present on a specific date
	@GetMapping("/employees/all/{date}/{orgId}")
	public List<AttendanceDto> getAllEmployees(@PathVariable String date, @PathVariable long orgId,
			@RequestParam(required = false) String workStatus) {
		OrganisationEntity org = orgRepo.findById(orgId).orElse(null);
		return attendanceService.getAllEmployeesByDate(date, org, workStatus);
	}

	// Fetch all employees present on a specific date With Manager
	@GetMapping("/employeesBasedOnManager/all/{date}/{orgId}/{mId}")
	public List<AttendanceDto> getAllEmployeesBasedOnManager(@PathVariable String date, @PathVariable long orgId,
			@PathVariable long mId, @RequestParam(required = false) String workStatus) {
		OrganisationEntity org = orgRepo.findById(orgId).orElse(null);
		Managers manager = managerRepo.findById(mId).orElse(null);

		return attendanceService.getAllEmployeesBasedOnManager(date, org, manager, workStatus);
	}

	// YESTERDAY
	/////////// Fetch all employees yesterday date ////////////////
	@GetMapping("/employees/all/yesterday/{date}/{orgId}")
	public List<AttendanceDto> getAllYesterdayEmployees(@PathVariable String date, @PathVariable long orgId,
			@RequestParam(required = false) String workStatus) {
		OrganisationEntity org = orgRepo.findById(orgId).orElse(null);
		LocalDate currentDate = LocalDate.parse(date);
		LocalDate yesterday = currentDate.minusDays(1);
		String dateStr = yesterday.toString();
		return attendanceService.getAllEmployeesByDate(dateStr, org, workStatus);
	}

	// Fetch all employees present on a specific date With Manager
	@GetMapping("/employeesBasedOnManager/all/yesterday/{date}/{orgId}/{mId}")
	public List<AttendanceDto> getAllYesterdayEmployeesBasedOnManager(@PathVariable String date,
			@PathVariable long orgId, @PathVariable long mId, @RequestParam(required = false) String workStatus) {
		OrganisationEntity org = orgRepo.findById(orgId).orElse(null);
		Managers manager = managerRepo.findById(mId).orElse(null);
		LocalDate currentDate = LocalDate.parse(date);
		LocalDate yesterday = currentDate.minusDays(1);
		String dateStr = yesterday.toString();
		return attendanceService.getAllEmployeesBasedOnManager(dateStr, org, manager, workStatus);
	}

	// last week
	/////////// Fetch all employees last week ////////////////
	@GetMapping("/employees/all/LastWeek/{date}/{orgId}")
	public List<AttendanceDto> getAllLastWeekEmployees(@PathVariable String date, @PathVariable long orgId,
			@RequestParam(required = false) String workStatus) {
		LocalDate currentDate = LocalDate.parse(date);
		LocalDate yesterday = currentDate.minusDays(6);
		String start = yesterday.toString();
		OrganisationEntity org = orgRepo.findById(orgId).orElse(null);
		return attendanceService.getAllEmployees(start, date, org, workStatus);
	}

/////////// Fetch all employees last week  With Manager////////////////
	@GetMapping("/employeesBasedOnManager/all/LastWeek/{date}/{orgId}/{mId}")
	public List<AttendanceDto> getAllLastWeekEmployeesBasedOnManager(@PathVariable String date,
			@PathVariable long orgId, @PathVariable long mId, @RequestParam(required = false) String workStatus) {
		LocalDate currentDate = LocalDate.parse(date);
		LocalDate yesterday = currentDate.minusDays(6);
		String start = yesterday.toString();
		OrganisationEntity org = orgRepo.findById(orgId).orElse(null);
		Managers manager = managerRepo.findById(mId).orElse(null);
		return attendanceService.getAllEmployeesBasedOnManagerBetweenDate(start, date, org, manager, workStatus);
	}

	// CurrentMonth
	/////////// Fetch all employees CurrentMonth ////////////////
	@GetMapping("/employees/all/currentMonth/{date}/{orgId}")
	public List<AttendanceDto> getAllCurrentMonthEmployees(@PathVariable String date, @PathVariable long orgId,
			@RequestParam(required = false) String workStatus) {
		LocalDate currentDate = LocalDate.parse(date);
		LocalDate startDate = currentDate.withDayOfMonth(1);

		// Calculate the end date: last day of the current month
		LocalDate endDate = currentDate.withDayOfMonth(currentDate.lengthOfMonth());

		String start = startDate.toString();
		String end = endDate.toString();
		OrganisationEntity org = orgRepo.findById(orgId).orElse(null);
		return attendanceService.getAllEmployees(start, end, org, workStatus);
	}

/////////// Fetch all employees CurrentMonth  With Manager  ////////////////
	@GetMapping("/employeesBasedOnManager/all/currentMonth/{date}/{orgId}/{mId}")
	public List<AttendanceDto> getAllCurrentMonthEmployeesBasedOnManager(@PathVariable String date,
			@PathVariable long orgId, @PathVariable long mId, @RequestParam(required = false) String workStatus) {
		LocalDate currentDate = LocalDate.parse(date);
		LocalDate startDate = currentDate.withDayOfMonth(1);

		// Calculate the end date: last day of the current month
		LocalDate endDate = currentDate.withDayOfMonth(currentDate.lengthOfMonth());

		String start = startDate.toString();
		String end = endDate.toString();
		OrganisationEntity org = orgRepo.findById(orgId).orElse(null);
		Managers manager = managerRepo.findById(mId).orElse(null);

		return attendanceService.getAllEmployeesBasedOnManagerBetweenDate(start, end, org, manager, workStatus);
	}

	// LastMonth
	/////////// Fetch all employees LastMonth ////////////////
	@GetMapping("/employees/all/LastMonth/{date}/{orgId}")
	public List<AttendanceDto> getAllLastMonthEmployees(@PathVariable String date, @PathVariable long orgId,
			@RequestParam(required = false) String workStatus) {
		LocalDate currentDate = LocalDate.parse(date);
		LocalDate firstDayOfLastMonth = currentDate.minusMonths(1).withDayOfMonth(1);
		LocalDate lastDayOfLastMonth = currentDate.minusMonths(1).withDayOfMonth(firstDayOfLastMonth.lengthOfMonth());

		String start = firstDayOfLastMonth.toString();
		String end = lastDayOfLastMonth.toString();
		OrganisationEntity org = orgRepo.findById(orgId).orElse(null);
		return attendanceService.getAllEmployees(start, end, org, workStatus);
	}

/////////// Fetch all employees LastMonth With Manager ////////////////
	@GetMapping("/employeesBasedOnManager/all/LastMonth/{date}/{orgId}/{mId}")
	public List<AttendanceDto> getAllLastMonthEmployees(@PathVariable String date, @PathVariable long orgId,
			@PathVariable long mId, @RequestParam(required = false) String workStatus) {
		LocalDate currentDate = LocalDate.parse(date);
		LocalDate firstDayOfLastMonth = currentDate.minusMonths(1).withDayOfMonth(1);
		LocalDate lastDayOfLastMonth = currentDate.minusMonths(1).withDayOfMonth(firstDayOfLastMonth.lengthOfMonth());

		String start = firstDayOfLastMonth.toString();
		String end = lastDayOfLastMonth.toString();
		OrganisationEntity org = orgRepo.findById(orgId).orElse(null);
		Managers manager = managerRepo.findById(mId).orElse(null);
		return attendanceService.getAllEmployeesBasedOnManagerBetweenDate(start, end, org, manager, workStatus);
	}

	/////////// Fetch all employees customDate ////////////////
	@GetMapping("/employees/all/customDate/{start}/{end}/{orgId}")
	public List<AttendanceDto> getAllCustomDateEmployees(@PathVariable String start, @PathVariable String end,
			@PathVariable long orgId, @RequestParam(required = false) String workStatus) {
		OrganisationEntity org = orgRepo.findById(orgId).orElse(null);
		return attendanceService.getAllEmployees(start, end, org, workStatus);
	}

/////////// Fetch all employees customDate ////////////////
	@GetMapping("/employeesBasedOnManager/all/customDate/{start}/{end}/{orgId}/{mId}")
	public List<AttendanceDto> getAllCustomDateEmployees(@PathVariable String start, @PathVariable String end,
			@PathVariable long orgId, @PathVariable long mId, @RequestParam(required = false) String workStatus) {
		OrganisationEntity org = orgRepo.findById(orgId).orElse(null);
		Managers manager = managerRepo.findById(mId).orElse(null);
		return attendanceService.getAllEmployeesBasedOnManagerBetweenDate(start, end, org, manager, workStatus);
	}

	// Get the count of distinct employees present on a specific date
	@GetMapping("/employees/count/{date}/{orgId}")
	public CountsDto countEmployeesPresentOnDate(@PathVariable String date, @PathVariable long orgId) {
		return attendanceService.countEmployeesPresentOnDate(date, orgId);
	}

	// Get the count of distinct employees present on a specific date For Manager
	@GetMapping("/employeesBasedOnManager/count/{date}/{orgId}/{mId}")
	public CountsDto countEmployeesPresentOnDate(@PathVariable String date, @PathVariable long orgId,
			@PathVariable long mId) {
		return attendanceService.countEmployeesPresentOnDateBasedOnManager(date, orgId, mId);
	}


//    @GetMappinssg("employee/count/{employeeId}/{year}/{date}")
//    public long countEmployeePresentDaysOnMonth(@PathVariable Long employeeId,@PathVariable int year,@PathVariable int month) {
//    	return attendanceService.countEmployeePresentDaysOnMonth(employeeId,year,month);
//    }

	// Endpoint to count attendance records by employeeId, month, and year
	@GetMapping("/count-by-month-year/{employeeId}/{year}/{month}")
	public CountsDto countAttendanceByMonthAndYear(@PathVariable String employeeId, @PathVariable int year,
			@PathVariable int month) {
//        EmployeeRegEntity employee = attendanceService.
		return attendanceService.countAttendanceByMonthAndYear(employeeId, year, month);
	}

	////////////////////////////////////////////////////////////////////
	// Today
	@GetMapping("/employees/no-checkin/{date}/{orgId}")
	public List<EmployeeRegEntityDto> getEmployeesWithoutCheckIn(@PathVariable String date, @PathVariable long orgId,
			@RequestParam(required = false) String workStatus) {
		return attendanceService.getEmployeesWithoutCheckIn(date, orgId, workStatus);

	}



	@GetMapping("/employeesBasedOnManager/no-checkin/{date}/{orgId}/{mId}")
	public List<EmployeeRegEntityDto> getEmployeesTodayWithoutCheckInBasedOnManager(
	    @PathVariable String date,
	    @PathVariable long orgId,
	    @PathVariable long mId,
	    @RequestParam(required = false) String workStatus) {

	    // No need to subtract days; use the provided date directly as "today"
	    return attendanceService.getEmployeesWithoutCheckInBasedOnManager(date, orgId, mId, workStatus);
	}




	///////////////// yesterday absentees list ///////////////
	@GetMapping("/employees/no-checkin/yesterday/{date}/{orgId}")
	public List<EmployeeRegEntityDto> getEmployeesYesterdayWithoutCheckIn(@PathVariable String date,
			@PathVariable long orgId, @RequestParam(required = false) String workStatus) {
		LocalDate currentDate = LocalDate.parse(date);
		LocalDate yesterday = currentDate.minusDays(1);
		String dateStr = yesterday.toString();
		return attendanceService.getEmployeesWithoutCheckIn(dateStr, orgId, workStatus);

	}

///////////////// yesterday absentees list  With Manager///////////////
	@GetMapping("/employeesBasedOnManager/no-checkin/yesterday/{date}/{orgId}/{mId}")
	public List<EmployeeRegEntityDto> getEmployeesYesterdayWithoutCheckInBasedOnManager(@PathVariable String date,
			@PathVariable long orgId, @PathVariable long mId, @RequestParam(required = false) String workStatus) {
		LocalDate currentDate = LocalDate.parse(date);
		LocalDate yesterday = currentDate.minusDays(1);
		String dateStr = yesterday.toString();
		return attendanceService.getEmployeesWithoutCheckInBasedOnManager(dateStr, orgId, mId, workStatus);

	}

	////////////////// last week absentees list //////////
	@GetMapping("/employees/no-checkin/lastWeek/{date}/{orgId}")
	public List<EmployeeRegEntityDto> getEmployeesLastWeekWithoutCheckIn(@PathVariable String date,
			@PathVariable long orgId, @RequestParam(required = false) String workStatus) {
		LocalDate currentDate = LocalDate.parse(date);
		LocalDate yesterday = currentDate.minusDays(6);
		String dateStr = yesterday.toString();

		return attendanceService.getEmployeesListWithoutCheckIn(dateStr, date, orgId, workStatus);

	}

	////////////////// last week absentees list With Manager//////////
	@GetMapping("/employeesBasedOnManager/no-checkin/lastWeek/{date}/{orgId}/{mId}")
	public List<EmployeeRegEntityDto> getEmployeesLastWeekWithoutCheckInBasedOnManager(@PathVariable String date,
			@PathVariable long orgId, @PathVariable long mId, @RequestParam(required = false) String workStatus) {
		LocalDate currentDate = LocalDate.parse(date);
		LocalDate yesterday = currentDate.minusDays(6);
		String dateStr = yesterday.toString();

		return attendanceService.getEmployeesListWithoutCheckInBasedOnManager(dateStr, date, orgId, mId, workStatus);

	}

	////////////////// custom dates absentees list //////////
	@GetMapping("/employees/no-checkin/customDate/{start}/{end}/{orgId}")
	public List<EmployeeRegEntityDto> getEmployeesCustomDatesWithoutCheckIn(@PathVariable String start,
			@PathVariable String end, @PathVariable long orgId, @RequestParam(required = false) String workStatus) {

		return attendanceService.getEmployeesListWithoutCheckIn(start, end, orgId, workStatus);

	}

//////////////////custom dates absentees list  With Manager//////////
	@GetMapping("/employeesBasedOnManager/no-checkin/customDate/{start}/{end}/{orgId}/{mId}")
	public List<EmployeeRegEntityDto> getEmployeesCustomDatesWithoutCheckInBasedOnManager(@PathVariable String start,
			@PathVariable String end, @PathVariable long orgId, @PathVariable long mId,
			@RequestParam(required = false) String workStatus) {

		return attendanceService.getEmployeesListWithoutCheckInBasedOnManager(start, end, orgId, mId, workStatus);

	}

	/////////// present need to update to absent /////////
	@DeleteMapping("absent/{employeeId}/{year}/{month}/{date}")
	public ResponseEntity<String> absentDay(@PathVariable String employeeId, @PathVariable long year,
			@PathVariable long month, @PathVariable long date) {
		attendanceService.removeAbsentDayIfExists(employeeId, year, month, date);

		return ResponseEntity.ok("Record deleted if it existed.");
	}

	//////////// absent need to update to present ////////////
	@PostMapping("/present/{employeeId}/{year}/{month}/{date}/{orgId}")
	public AttendanceDto presentDay(@PathVariable String employeeId, @PathVariable long year, @PathVariable long month,
			@PathVariable long date, @PathVariable long orgId,
			@RequestParam(required = false) String adminPunchReason) {

		OrganisationEntity org = orgRepo.findById(orgId)
				.orElseThrow(() -> new IllegalArgumentException("Organization not found"));

		String formattedDate = String.format("%04d-%02d-%02d", year, month, date);

		Attendance attendance;
		// Try to find Employee
		Optional<EmployeeRegEntity> employeeOpt = employeeRepo.findByEmployeeId(employeeId);

		if (employeeOpt.isPresent()) {
			attendance = attendanceService.markAttendance(employeeOpt.get().getEmployeeId(), formattedDate,
					adminPunchReason);
			attendance.setStatus("Admin");
			attendance.setOrganisation(org);
			attendanceRepo.save(attendance);
			return convertToDto(attendance);
		}

		// Try to find Manager
		Optional<Managers> managerOpt = managerRepo.findByEmployeeId(employeeId);
		if (managerOpt.isPresent()) {
			attendance = attendanceService.markAttendanceManager(managerOpt.get().getEmployeeId(), formattedDate,
					adminPunchReason);
			attendance.setStatus("Admin");
			attendance.setOrganisation(org);
			attendanceRepo.save(attendance);
			return convertToDto(attendance);
		}

		throw new IllegalArgumentException("No Employee or Manager found with ID: " + employeeId);
	}

	private AttendanceDto convertToDto(Attendance attendance) {
		AttendanceDto dto = new AttendanceDto();
		dto.setId(attendance.getId());
		dto.setDate(attendance.getDate());
		dto.setEmployeeId(attendance.getEmployeeId());
		dto.setFirstName(attendance.getFirstName());
		dto.setLastName(attendance.getLastName());
		dto.setEmpId(attendance.getEmpId());
		dto.setCheckIn(attendance.getCheckIn());
		dto.setCheckOut(attendance.getCheckOut());
		dto.setNumberOfHours(attendance.getNumberOfHours());
		dto.setCheckInPic(attendance.getCheckInPic());
		dto.setCheckOutPic(attendance.getCheckOutPic());
		dto.setInLatitude(attendance.getInLatitude());
		dto.setInLongitude(attendance.getInLongitude());
		dto.setOutLatitude(attendance.getOutLatitude());
		dto.setOutLongitude(attendance.getOutLongitude());
		dto.setCheckinLocation(attendance.getCheckinLocation());
		dto.setCheckoutLocation(attendance.getCheckoutLocation());
		dto.setStatus(attendance.getStatus());
		dto.setAdminPunchReason(attendance.getAdminPunchReason());
		return dto;
	}

	@GetMapping("/count-week-off/{year}/{month}")
	public int getNumberOfSundays(@PathVariable int year, @PathVariable int month) {
		// Create a YearMonth object for the specified year and month
		YearMonth yearMonth = YearMonth.of(year, month);

		// Start from the first day of the month
		LocalDate firstDayOfMonth = yearMonth.atDay(1);

		// Get the total number of days in the month
		int totalDaysInMonth = yearMonth.lengthOfMonth();

		// Initialize a counter for Sundays
		int sundayCount = 0;

		// Iterate over each day of the month
		for (int day = 1; day <= totalDaysInMonth; day++) {
			LocalDate currentDate = firstDayOfMonth.withDayOfMonth(day);
			// Check if the current day is a Sunday
			if (currentDate.getDayOfWeek() == DayOfWeek.SUNDAY) {
				sundayCount++;
			}
		}

		return sundayCount;
	}

	////////////// full day count ///////////////////

	@GetMapping("/fullDay-count-by-month-year/{employee}/{year}/{month}")
	public long countAttendanceByMonthAndYearPresent(@PathVariable EmployeeRegEntity employee, @PathVariable int year,
			@PathVariable int month) {
		return attendanceService.countAttendanceByMonthAndYearPresent(employee, year, month);
	}

	/////////////// Admin half day update ///////////////
	@PostMapping("/halfDay/{employeeId}/{year}/{month}/{date}")
	public AttendanceDto halfDay(@PathVariable String employeeId, @PathVariable long year, @PathVariable long month,
			@PathVariable long date, @RequestParam(required = false) String adminPunchReason) {
		String formattedDate = String.format("%04d-%02d-%02d", year, month, date);
		Attendance attendance = attendanceService.markHalfDay(employeeId, formattedDate, adminPunchReason);
		return convertToDto(attendance);
	}

	//////////////// count half days Attendance ////////////////
	@GetMapping("/halfDayCount/{employeeId}/{year}/{month}")
	public long countHalfDayAttendance(@PathVariable String employeeId, @PathVariable int year,
			@PathVariable int month) {
		return attendanceService.countHalfDaysAttendance(employeeId, year, month);
	}

	/////////////// Convert half day to full day ///////////////
	@PostMapping("/fullDay/{employeeId}/{year}/{month}/{date}")
	public AttendanceDto convertFullDay(@PathVariable String employeeId, @PathVariable long year,
			@PathVariable long month, @PathVariable long date,
			@RequestParam(required = false) String adminPunchReason) {
		String formattedDate = String.format("%04d-%02d-%02d", year, month, date);
		Attendance attendance = attendanceService.convertToFullDay(employeeId, formattedDate, adminPunchReason);
		return convertToDto(attendance);
	}

	@GetMapping("/status/{employeeId}/{date}")
	public ResponseEntity<Object> getAttendanceStatus(@PathVariable String employeeId, @PathVariable String date) {

		Optional<Attendance> optionalAttendance = attendanceRepository.findByEmployeeIdAndDate(employeeId, date);

		if (optionalAttendance.isEmpty()) {
			// Return 200 OK with empty JSON object or list (as per your design)
			return ResponseEntity.ok(Collections.emptyMap()); // or use Collections.emptyList() for []
		}

		Attendance attendance = optionalAttendance.get();
		AttendanceStatusResponse response = new AttendanceStatusResponse();
		response.setCheckOutId(attendance.getId());
		response.setDate(attendance.getDate());

		if (attendance.getCheckIn() != null && !attendance.getCheckIn().isEmpty()
				&& (attendance.getCheckOut() == null || attendance.getCheckOut().isEmpty())) {
			response.setStatus("checkedIn");
		} else {
			response.setStatus("notCheckedIn");
		}

		return ResponseEntity.ok(response);
	}

/////////////////////////////////////////////////////////////////////////////////////////////	
///////////////////////////////////WORKFROMHOME//////////////////////////////////////////////
/////////////////////////////////////////////////////////////////////////////////////////////	

}
