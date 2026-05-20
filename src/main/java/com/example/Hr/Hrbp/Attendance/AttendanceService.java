package com.example.Hr.Hrbp.Attendance;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

import com.example.Hr.Hrbp.Authentication.user.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeDTO;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntity;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntityDto;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegRepository;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegService;
import com.example.Hr.Hrbp.Holiday.HolidayCalender;
import com.example.Hr.Hrbp.Holiday.HolidayRepo;
import com.example.Hr.Hrbp.LeaveRequest.LeaveRequestEntity;
import com.example.Hr.Hrbp.LeaveRequest.LeaveRequestRepository;
import com.example.Hr.Hrbp.Managers.ManagerRepo;
import com.example.Hr.Hrbp.Managers.Managers;
import com.example.Hr.Hrbp.Organisation.OrganisationEntity;
import com.example.Hr.Hrbp.Organisation.OrganisationRepository;
import com.example.Hr.Hrbp.emailOTPverification.EmailService;

import jakarta.mail.MessagingException;
import jakarta.persistence.EntityNotFoundException;

@Service
public class AttendanceService {

	@Autowired
	private EmployeeRegRepository employeeRepo;

	@Autowired
	private AttendanceRepo attendanceRepository;

	@Autowired
	private GeocodingService geocodingService;

	@Autowired
	private HolidayRepo holidayRepo;

	@Autowired
	private LeaveRequestRepository leaveReqRepo;
	@Autowired
	private OrganisationRepository orgRepo;

	@Autowired
	private EmailService emailservice;

	@Autowired
	public EmployeeRegService employeeService;

	@Autowired
	private ManagerRepo managerRepo;

//    @Autowired
//    private MSSQLAttendanceRepository mssqlAttendanceRepository;

	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

	private final TaskScheduler taskScheduler;

	public AttendanceService() {
		ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
		scheduler.initialize();
		this.taskScheduler = scheduler;
	}

	@Scheduled(cron = "0 44 17 * * ?") // Runs at 6 AM daily to schedule reminders
	public void scheduleReminders() {
		List<EmployeeRegEntity> employees = employeeRepo.findAll();
		LocalDate today = LocalDate.now();

		for (EmployeeRegEntity employee : employees) {
			try {
				String shiftTimeStr = employee.getShift(); // Example: "09:00"
				LocalTime shiftTime = LocalTime.parse(shiftTimeStr);

				// Reminder should be sent 15 minutes after shift starts
				LocalTime reminderTime = shiftTime.plusMinutes(15);
				LocalDateTime now = LocalDateTime.now();

				// Convert reminder time to today's date
				LocalDateTime todayReminder = today.atTime(reminderTime);

				// Skip if reminder time has already passed
				if (todayReminder.isBefore(now)) {
					continue;
				}

				// Check if the employee has already punched in
				Attendance attendace = attendanceRepository.findAllByEmployeeIdAndDate(employee.getEmployeeId(),
						now.toString());

				// Send reminder only if no punch-in record exists
				if (attendace == null) {
					Instant scheduleInstant = todayReminder.atZone(ZoneId.systemDefault()).toInstant();

					taskScheduler.schedule(() -> {
						try {
							emailservice.sendNotificationEmail(employee.getEmailId(), employee.getFatherName());
						} catch (MessagingException e) {
							e.printStackTrace();
						}
					}, scheduleInstant);

					System.out.println("Scheduled reminder for " + employee.getEmailId() + " at " + scheduleInstant);
				}

			} catch (Exception e) {
				System.err.println("Error scheduling reminder for " + employee.getEmailId() + ": " + e.getMessage());
			}
		}
	}

	//FOR Employee
	public AttendanceDto checkIn(EmployeeRegEntity employee, MultipartFile checkInPic, double inLatitude,
			double inLongitude) throws IOException {


	    ZoneId zone = ZoneId.of("Asia/Kolkata");
	    LocalDate today = LocalDate.now(zone);
	    String todayString = today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));		OrganisationEntity org = employee.getOrganisation();

		// Get organization's registered latitude and longitude
		double orgLatitude = org.getLatitude(); // Assuming OrganisationEntity has these fields
		double orgLongitude = org.getLongitude();

		// Validate the employee's location within 100 meters
		if (employee.getWorkStatus().equals("WFO")) {
			double distance = calculateDistance(orgLatitude, orgLongitude, inLatitude, inLongitude);

			System.out.println("distance :" + distance);
			double radius = org.getRadius();
			if (distance > radius / 1000) { // 0.1 km = 100 meters
				throw new IllegalStateException("Must be within " + radius + " meters.");
			}
		}

		// Check if today is a holiday
		HolidayCalender hc = holidayRepo.findByHolidayDateAndOrganisation(todayString, org);
		if (hc != null) {
			throw new IllegalStateException("Today is a holiday, you can't punch in.");
		}

		// Check for approved leave
		List<LeaveRequestEntity> approvedLeaveRequests = leaveReqRepo.findApprovedLeaveByEmployeeAndDate(employee,
				today);
		if (!approvedLeaveRequests.isEmpty()) {
			throw new IllegalStateException("Employee is on approved leave today, you can't punch in.");
		}

		// Check if already checked in
		Attendance todayAttendance = attendanceRepository.findByEmployeeIdAndDate(employee.getEmployeeId(), todayString).orElse(null);
		if (todayAttendance != null) {
			throw new IllegalStateException("Employee has already checked in today.");
		}

		// Proceed with the check-in process
		Attendance attendance = new Attendance();
		attendance.setEmployee(employee);
		attendance.setDate(todayString);

		if (!checkInPic.isEmpty()) {
			byte[] compressedProfilePic = compressImage(checkInPic);
			attendance.setCheckInPic(compressedProfilePic);
		}

		// Get current time and format it
	    ZonedDateTime indiaTime = ZonedDateTime.now(ZoneId.of("Asia/Kolkata"));
	    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a");
	    String formattedTime = indiaTime.format(formatter);

		attendance.setCheckIn(formattedTime);
		attendance.setInLatitude(inLatitude);
		attendance.setInLongitude(inLongitude);
		attendance.setEmpId(employee.getEmpId());
		attendance.setEmployeeId(employee.getEmployeeId());
		attendance.setFirstName(employee.getFirstName());
		attendance.setLastName(employee.getLastName());
		attendance.setOrganisation(employee.getOrganisation());
		attendance.setNumberOfHours(8);
		attendance.setStatus("Employee");
		attendance.setWorkStatus(employee.getWorkStatus());
		attendance.setManagers(employee.getManager());

		// Get location from coordinates
		String locationName = geocodingService.getAddress(inLatitude, inLongitude);
		attendance.setCheckinLocation(locationName);

		// Save attendance record
		Attendance savedAttendance = attendanceRepository.save(attendance);

		return convertToDto(savedAttendance);
	}
	
	
	//FOR Manager
		public AttendanceDto checkInManager(Managers employee, MultipartFile checkInPic, double inLatitude,
				double inLongitude) throws IOException {


		    ZoneId zone = ZoneId.of("Asia/Kolkata");
		    LocalDate today = LocalDate.now(zone);
		    String todayString = today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));		OrganisationEntity org = employee.getOrganisation();

			// Get organization's registered latitude and longitude
			double orgLatitude = org.getLatitude(); // Assuming OrganisationEntity has these fields
			double orgLongitude = org.getLongitude();

			// Validate the employee's location within 100 meters
			if (employee.getWorkStatus().equals("WFO")) {
				double distance = calculateDistance(orgLatitude, orgLongitude, inLatitude, inLongitude);

				System.out.println("distance :" + distance);
				double radius = org.getRadius();
				if (distance > radius / 1000) { // 0.1 km = 100 meters
					throw new IllegalStateException("Must be within " + radius + " meters.");
				}
			}

			// Check if today is a holiday
			HolidayCalender hc = holidayRepo.findByHolidayDateAndOrganisation(todayString, org);
			if (hc != null) {
				throw new IllegalStateException("Today is a holiday, you can't punch in.");
			}

			// Check for approved leave
			List<LeaveRequestEntity> approvedLeaveRequests = leaveReqRepo.findApprovedLeaveByManagersAndDate(employee,
					today);
			if (!approvedLeaveRequests.isEmpty()) {
				throw new IllegalStateException("You are on leave,you can't punch in.");
			}

			// Check if already checked in
			Attendance todayAttendance = attendanceRepository.findByEmployeeIdAndDate(employee.getEmployeeId(), todayString).orElse(null);
			if (todayAttendance != null) {
				throw new IllegalStateException("Manager has already checked in today.");
			}

			// Proceed with the check-in process
			Attendance attendance = new Attendance();
			attendance.setDate(todayString);

			if (!checkInPic.isEmpty()) {
				byte[] compressedProfilePic = compressImage(checkInPic);
				attendance.setCheckInPic(compressedProfilePic);
			}

			// Get current time and format it
		    ZonedDateTime indiaTime = ZonedDateTime.now(ZoneId.of("Asia/Kolkata"));
		    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a");
		    String formattedTime = indiaTime.format(formatter);

			attendance.setCheckIn(formattedTime);
			attendance.setInLatitude(inLatitude);
			attendance.setInLongitude(inLongitude);
			attendance.setEmpId(employee.getmId());
			attendance.setEmployeeId(employee.getEmployeeId());
			attendance.setFirstName(employee.getFirstName());
			attendance.setLastName(employee.getLastName());
			attendance.setOrganisation(employee.getOrganisation());
			attendance.setNumberOfHours(8);
			attendance.setStatus("Manager");
			attendance.setWorkStatus(employee.getWorkStatus());
			attendance.setManagers(employee);

			// Get location from coordinates
			String locationName = geocodingService.getAddress(inLatitude, inLongitude);
			attendance.setCheckinLocation(locationName);

			// Save attendance record
			Attendance savedAttendance = attendanceRepository.save(attendance);

			return convertToDto(savedAttendance);
		}

	private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
		final int R = 6371; // Radius of Earth in kilometers

		double latDistance = Math.toRadians(lat2 - lat1);
		double lonDistance = Math.toRadians(lon2 - lon1);

		double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2) + Math.cos(Math.toRadians(lat1))
				* Math.cos(Math.toRadians(lat2)) * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);

		double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
		return R * c; // Distance in kilometers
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
		dto.setWorkStatus(attendance.getWorkStatus());
		dto.setAdminPunchReason(attendance.getAdminPunchReason());

		return dto;
	}

	public AttendanceDto checkOut(Long attendanceId, MultipartFile checkOutPic, double outLatitude, double outLongitude)
			throws IOException {

		 // Get current date and time in IST
	    ZoneId indiaZone = ZoneId.of("Asia/Kolkata");
	    ZonedDateTime indiaTime = ZonedDateTime.now(indiaZone);
	    LocalDate date = indiaTime.toLocalDate();
	    String formattedDate = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));


		Attendance attendance = attendanceRepository.findByIdAndDate(attendanceId, formattedDate);

		// Format checkout time (12-hour format)
	    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a");
	    String formattedCheckOutTime = indiaTime.format(formatter);
	    attendance.setCheckOut(formattedCheckOutTime);


		// Store the formatted checkout time as a String
		attendance.setCheckOut(formattedCheckOutTime); // Assuming check-out time is stored as String in the DB


		if (!checkOutPic.isEmpty()) {
			byte[] compressedProfilePic = compressImage(checkOutPic);
			attendance.setCheckOutPic(compressedProfilePic);
		}
		attendance.setOutLatitude(outLatitude);
		attendance.setOutLongitude(outLongitude);
		// Detect role
	    if (attendance.getEmployee() != null) {
	        attendance.setStatus("Employee");
	    } else if (attendance.getManagers() != null) {
	        attendance.setStatus("Manager");
	    } else {
	        attendance.setStatus("Unknown");
	    }

		// Reuse the location if the latitude and longitude are the same
		if (attendance.getInLatitude() == outLatitude && attendance.getInLongitude() == outLongitude) {
			attendance.setCheckoutLocation(attendance.getCheckinLocation());
		} else {
			String locationName = geocodingService.getAddress(outLatitude, outLongitude);
			attendance.setCheckoutLocation(locationName);
		}

		// Parse the check-in and check-out times from String to LocalTime
		DateTimeFormatter parser = DateTimeFormatter.ofPattern("hh:mm a"); // Parse 12-hour format
		LocalTime checkInTimeParsed = LocalTime.parse(attendance.getCheckIn(), parser);
		LocalTime checkOutTimeParsed = LocalTime.parse(formattedCheckOutTime, parser);

		// Calculate hours worked based on parsed LocalTime values
		if (checkInTimeParsed != null) {
			long hoursWorked = calculateHoursWorked(checkInTimeParsed, checkOutTimeParsed);
			attendance.setNumberOfHours(hoursWorked);
		}

		attendanceRepository.save(attendance);
		return convertToDto(attendance);
	}

	// TODAY&YESTERDAY
//	public List<EmployeeRegEntityDto> getEmployeesWithoutCheckIn(String date, long orgId, String workStatus) {
//		OrganisationEntity organisation = orgRepo.findById(orgId).orElseThrow();
//
//		List<EmployeeRegEntity> employeesWithoutCheckIn;
//
//		if (workStatus == null || workStatus.isEmpty()) {
//			employeesWithoutCheckIn = attendanceRepository.findEmployeesWithoutCheckInDateAndOrganisation(date,
//					organisation);
//		} else {
//			employeesWithoutCheckIn = attendanceRepository
//					.findEmployeesWithoutCheckInDateAndOrganisationAndWorkStatus(date, organisation, workStatus);
//		}
//
//		return converToDto(employeesWithoutCheckIn, date);
//	}
	
	
//	public List<EmployeeRegEntityDto> getEmployeesWithoutCheckIn(String date, long orgId, String workStatus) {
//	    OrganisationEntity organisation = orgRepo.findById(orgId)
//	            .orElseThrow(() -> new IllegalArgumentException("Organisation not found"));
//
//	    List<EmployeeRegEntity> employees;
//	    List<Managers> managers;
//
//	    if (workStatus == null || workStatus.isEmpty()) {
//	        employees = attendanceRepository.findEmployeesWithoutCheckInDateAndOrganisation(date, organisation);
//	        managers = managerRepo.findManagersWithoutCheckInDateAndOrganisation(date, organisation);
//	    } else {
//	        employees = attendanceRepository.findEmployeesWithoutCheckInDateAndOrganisationAndWorkStatus(date, organisation, workStatus);
//	        managers = managerRepo.findManagersWithoutCheckInDateAndOrganisationAndWorkStatus(date, organisation, workStatus);
//	    }
//
//	    List<EmployeeRegEntityDto> dtos = new ArrayList<>();
//	    dtos.addAll(converToDto(employees, date));
//	    dtos.addAll(converToDtoManager(managers, date)); // You must have overloaded `converToDto` method for Managers
//
//	    return dtos;
//	}

	public List<EmployeeRegEntityDto> getEmployeesWithoutCheckIn(String date, long orgId, String workStatus) {
		OrganisationEntity organisation = orgRepo.findById(orgId)
				.orElseThrow(() -> new IllegalArgumentException("Organisation not found"));

		List<EmployeeRegEntity> employees;
		List<Managers> managers;

		// Fetch employees and managers without check-in for given date and organization with optional workStatus
		if (workStatus == null || workStatus.isEmpty()) {
			employees = attendanceRepository.findEmployeesWithoutCheckInDateAndOrganisation(date, organisation);
			managers = managerRepo.findManagersWithoutCheckInDateAndOrganisation(date, organisation);
		} else {
			employees = attendanceRepository.findEmployeesWithoutCheckInDateAndOrganisationAndWorkStatus(date, organisation, workStatus);
			managers = managerRepo.findManagersWithoutCheckInDateAndOrganisationAndWorkStatus(date, organisation, workStatus);
		}

		List<EmployeeRegEntityDto> dtos = new ArrayList<>();

		// Convert employees to DTOs with absent status
		dtos.addAll(converToDto(employees, date));
		// Convert managers to DTOs with absent status — method overload to handle Managers entity list
		dtos.addAll(converToDtoManager(managers, date));

		return dtos;
	}





	// Manager Today&Yesterday
	public List<EmployeeRegEntityDto> getEmployeesWithoutCheckInBasedOnManager(String date, long orgId, long mId, String workStatus) {
		OrganisationEntity organisation = orgRepo.findById(orgId)
				.orElseThrow(() -> new RuntimeException("Organisation not found with ID: " + orgId));

		Managers manager = managerRepo.findById(mId)
				.orElseThrow(() -> new RuntimeException("Manager not found with ID: " + mId));

		List<EmployeeRegEntity> employeesWithoutCheckIn;

		if (workStatus == null || workStatus.isEmpty()) {
			employeesWithoutCheckIn = attendanceRepository.findEmployeesWithoutCheckInDateAndOrganisationBasedOnManager(
					date, organisation, manager);
		} else {
			employeesWithoutCheckIn = attendanceRepository.findEmployeesWithoutCheckInDateAndOrganisationBasedOnManagerWithWorkStatus(
					date, organisation, manager, workStatus);
		}

		return converToDto(employeesWithoutCheckIn, date);
	}



//	public List<EmployeeRegEntityDto> getEmployeesWithoutCheckInBasedOnManager(String date, long orgId, long mId,
//			String workStatus) {
//		OrganisationEntity organisation = orgRepo.findById(orgId)
//				.orElseThrow(() -> new RuntimeException("Organisation not found with ID: " + orgId));
//
//		Managers manager = managerRepo.findById(mId)
//				.orElseThrow(() -> new RuntimeException("Manager not found with ID: " + mId));
//
//		List<EmployeeRegEntity> employeesWithoutCheckIn;
//
//		if (workStatus == null || workStatus.isEmpty()) {
//
//			employeesWithoutCheckIn = attendanceRepository
//					.findEmployeesWithoutCheckInDateAndOrganisationBasedOnManager(date, organisation, manager);
//		} else {
//
//			employeesWithoutCheckIn = attendanceRepository
//					.findEmployeesWithoutCheckInDateAndOrganisationBasedOnManagerWithWorkStatus(date, organisation,
//							manager, workStatus);
//		}
//
//		return converToDto(employeesWithoutCheckIn, date);
//	}



	private List<EmployeeRegEntityDto> converToDto(List<EmployeeRegEntity> attendences, String date) {
		List<EmployeeRegEntityDto> all = new ArrayList<>();
		for (EmployeeRegEntity emp : attendences) {

			EmployeeRegEntityDto dto = new EmployeeRegEntityDto();
			dto.setDate(date);
			dto.setEmailId(emp.getEmailId());
			dto.setEmpId(emp.getEmpId());
			dto.setEmployeeId(emp.getEmployeeId());
			dto.setFirstName(emp.getFirstName());
			dto.setLastName(emp.getLastName());
			dto.setStatus("absent");
			dto.setWorkStatus(emp.getWorkStatus());
			all.add(dto);
		}
		return all;
	}

	
	private List<EmployeeRegEntityDto> converToDtoManager(List<Managers> attendences, String date) {
		List<EmployeeRegEntityDto> all = new ArrayList<>();
		for (Managers emp : attendences) {
			EmployeeRegEntityDto dto = new EmployeeRegEntityDto();
			dto.setDate(date);
			dto.setEmailId(emp.getEmailId());
			dto.setEmpId(emp.getmId());
			dto.setEmployeeId(emp.getEmployeeId());
			dto.setFirstName(emp.getFirstName());
			dto.setLastName(emp.getLastName());
			// dto.setProfilePic(emp.getProfilePic());
			dto.setStatus("absent");
			dto.setWorkStatus(emp.getWorkStatus());
			all.add(dto);
		}
		return all;
	}
	


	private long calculateHoursWorked(LocalTime checkInTime, LocalTime checkOutTime) {
		Duration duration = Duration.between(checkInTime, checkOutTime);
		return duration.toHours();
	}

	public AttendanceDto findByEmployeeAndDate(EmployeeDTO employee, String date) {
		Attendance attendance = attendanceRepository.findByEmployeeIdAndDate(employee.getEmployeeId(), date).orElse(null);
		if(attendance == null) return null;
		return convertToDto(attendance);
	}

	public List<AttendanceDto> getAllAttendanceByEmployee(EmployeeDTO employee) {
		List<Attendance> attendances = attendanceRepository.findByEmployeeId(employee.getEmployeeId());
		return attendances.stream().map(this::convertToAttendanceDto).collect(Collectors.toList());

	}

	public Map<Integer, List<AttendanceDto>> getMonthlyAttendance(String employeeId, int year) {
		Map<Integer, List<AttendanceDto>> monthlyAttendance = new HashMap<>();

		for (int month = 1; month <= 12; month++) {
			String datePrefix = String.format("%04d-%02d", year, month);
			long minHours = 4;

			// Fetch Attendance entities from the repository
			List<Attendance> attendances = attendanceRepository
					.findByEmployeeIdAndDateStartingWithAndNumberOfHoursGreaterThan(employeeId, datePrefix, minHours);

			// Convert Attendance entities to AttendanceDto
			List<AttendanceDto> attendanceDtos = attendances.stream().map(attendance -> {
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
				return dto;
			}).toList();

			// Add the month and its corresponding DTO list to the map
			monthlyAttendance.put(month, attendanceDtos);
		}

		return monthlyAttendance;
	}

	public List<AttendanceDto> getAttendanceByEmployeeForMonth(String employeeId, int year, int month) {
		String datePrefix = String.format("%04d-%02d", year, month);
		long minHours = 4; // Filter for noOfHours greater than 4
		List<Attendance> attendances = attendanceRepository
				.findByEmployeeIdAndDateStartingWithAndNumberOfHoursGreaterThan(employeeId, datePrefix, minHours);
		return attendances.stream().map(this::convertToAttendanceDto).collect(Collectors.toList());
	}

	public List<AttendanceDto> getHalfDayAttendanceByEmployeeForMonth(String employeeId, int year, int month) {
		String datePrefix = String.format("%04d-%02d", year, month);
		long maxHours = 4; // Filter for noOfHours less than or equal to 4
		List<Attendance> attendances = attendanceRepository
				.findByEmployeeIdAndDateStartingWithAndNumberOfHoursLessThanEqual(employeeId, datePrefix, maxHours);
		return attendances.stream().map(this::convertToAttendanceDto).collect(Collectors.toList());
	}

	public List<AttendanceDto> getAllEmployeesByDate(String date, OrganisationEntity orgId, String workStatus) {
		// Fetch attendance records from the repository

		List<Attendance> attendances;

		if (workStatus == null || workStatus.isEmpty()) {
			attendances = attendanceRepository.findAllByDateAndOrganisation(date, orgId);
		} else {
			attendances = attendanceRepository.findAllByDateAndOrganisationAndWorkStatus(date, orgId, workStatus);
		}

		// Convert the attendance entities into AttendanceDto objects
		return attendances.stream().map(this::convertToAttendanceDto).collect(Collectors.toList());
	}

	// Based On Manager For Today And YesterDay
	public List<AttendanceDto> getAllEmployeesBasedOnManager(
			String date, OrganisationEntity organisation, Managers managers, String workStatus) {

		System.out.println("date :"+date);
		List<Attendance> attendances;
		if (workStatus == null || workStatus.isEmpty()) {
			attendances = attendanceRepository.findAllByDateAndOrganisationAndManagersAndEmployeeIsNotNull(
					date, organisation, managers
			);
		} else {
			attendances = attendanceRepository.findAllByDateAndOrganisationAndManagersAndWorkStatusAndEmployeeIsNotNull(
					date, organisation, managers, workStatus
			);
		}

		return attendances.stream().map(this::convertToAttendanceDto).collect(Collectors.toList());
	}


	// Based On Manager For Between
	public List<AttendanceDto> getAllEmployeesBasedOnManagerBetweenDate(String start, String end,
			OrganisationEntity org, Managers managers, String workStatus) {

		List<Attendance> attendances;

		if (workStatus == null || workStatus.isEmpty()) {
			attendances = attendanceRepository.findByDateBetweenAndOrganisationAndManagersAndEmployeeIsNotNull(start, end, org, managers);
		} else {
			attendances = attendanceRepository.findByDateBetweenAndOrganisationAndManagersAndWorkStatusAndEmployeeIsNotNull(start, end, org,
					managers, workStatus);
		}

		return attendances.stream().map(this::convertToAttendanceDto).collect(Collectors.toList());
	}

	private AttendanceDto convertToAttendanceDto(Attendance attendance) {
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
		//dto.setCheckInPic(attendance.getCheckInPic());
		//dto.setCheckOutPic(attendance.getCheckOutPic());
		dto.setInLatitude(attendance.getInLatitude());
		dto.setInLongitude(attendance.getInLongitude());
		dto.setOutLatitude(attendance.getOutLatitude());
		dto.setOutLongitude(attendance.getOutLongitude());
		dto.setCheckinLocation(attendance.getCheckinLocation());
		dto.setCheckoutLocation(attendance.getCheckoutLocation());
//        dto.setStatus(attendance.getStatus());
		dto.setStatus(attendance.getStatus());
		dto.setWorkStatus(attendance.getWorkStatus());
		return dto;
	}

	public List<AttendanceDto> getAllEmployees(String start, String end, OrganisationEntity org, String workStatus) {

		List<Attendance> attendances;

		if (workStatus == null || workStatus.isEmpty()) {
			attendances = attendanceRepository.findByDateBetweenAndOrganisation(start, end, org);
		} else {
			attendances = attendanceRepository.findByDateBetweenAndOrganisationAndWorkStatus(start, end, org,
					workStatus);
		}

		return attendances.stream().map(this::convertToAttendanceDto).collect(Collectors.toList());
	}

	public CountsDto countEmployeesPresentOnDate(String date, long orgId) {
		OrganisationEntity org = orgRepo.findById(orgId).orElse(null);
		long present = attendanceRepository.countDistinctEmployeesByDateAndOrganisation(date, org);
		long total = employeeService.getTotalEmployeeCountByOrganisation(orgId);
		

		CountsDto dto = new CountsDto();
		long absent = total - present;
		dto.setAbsent(absent);
		dto.setPresent(present);
		dto.setTotal(total);
		return dto;
	}

	public CountsDto countEmployeesPresentOnDateBasedOnManager(String date, long orgId, long mId) {
		OrganisationEntity org = orgRepo.findById(orgId).orElse(null);
		Managers manager = managerRepo.findById(mId).orElse(null);

		long present = attendanceRepository.countDistinctEmployeeByDateAndOrganisationAndManagersAndEmployeeIsNotNull(date, org, manager);
		long total = employeeService.getTotalEmployeeCountByOrganisationBasedOnManager(orgId, manager);

		CountsDto dto = new CountsDto();
		long absent = total - present;
		dto.setAbsent(absent);
		dto.setPresent(present);
		dto.setTotal(total);
		return dto;
	}

	/////////////// Get count employee present days in a
	/////////////// month//////////////////////////
	// public long countEmployeePresentDaysOnMonth(Long employeeId, int year, int
	/////////////// month) {
	// return
	/////////////// attendenceRepository.countDistinctByEmployeeIdAndYearAndMonth(employeeId,year,month);
	// }

	// private static final DateTimeFormatter DATE_FORMATTER =
	// DateTimeFormatter.ofPattern("yyyy-MM-dd");

	public CountsDto countAttendanceByMonthAndYear(String employeeId, int year, int month) {
		LocalDate startDate = LocalDate.of(year, month, 1);
		LocalDate currentDate = LocalDate.now();

		// Ensure the end date is either current date or end of the month
		LocalDate endDate = (currentDate.getYear() == year && currentDate.getMonthValue() == month) ? currentDate
				: startDate.withDayOfMonth(startDate.lengthOfMonth());

		// Get attended dates
		List<String> attendedDates = attendanceRepository.findAttendanceDatesByEmployeeIdAndDateBetween(employeeId,
				startDate.format(DATE_FORMATTER), endDate.format(DATE_FORMATTER));

		Set<LocalDate> attendedDateSet = attendedDates.stream().map(date -> LocalDate.parse(date, DATE_FORMATTER))
				.collect(Collectors.toSet());

		// Get holiday dates (as strings), then convert to LocalDate
		List<String> holidayDates = holidayRepo.findHolidaysBetweenDates(startDate.format(DATE_FORMATTER),
				endDate.format(DATE_FORMATTER));

		Set<LocalDate> holidaySet = holidayDates.stream().map(date -> LocalDate.parse(date, DATE_FORMATTER))
				.collect(Collectors.toSet());

		// Count absent days (excluding Sundays and holidays)
		long absent = startDate.datesUntil(endDate.plusDays(1)).filter(date -> !attendedDateSet.contains(date)) // not
																												// attended
				.filter(date -> date.getDayOfWeek() != DayOfWeek.SUNDAY) // not Sunday
				.filter(date -> !holidaySet.contains(date)) // not a holiday
				.count();

		long present = attendedDateSet.size();
		long holidayCount = holidaySet.size();
		long totalPresent = present;

		// Prepare DTO
		CountsDto dto = new CountsDto();
		dto.setPresent(totalPresent);
		dto.setAbsent(absent);
		dto.setHoliday(holidayCount); // only if you have this field in DTO

		return dto;
	}

	public void removeAbsentDayIfExists(String employeeId, long year, long month, long date) {
		// Convert year, month, and date to a String in the format "yyyy-MM-dd"
		LocalDate localDate = LocalDate.of((int) year, (int) month, (int) date);
		String dateString = localDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

		// Find the attendance record
		Optional<Attendance> attendanceOpt = attendanceRepository.findByEmployeeIdAndDate(employeeId, dateString);

		// If found, delete the record
		if (attendanceOpt.isPresent()) {
			attendanceRepository.deleteByEmployeeIdAndDate(employeeId, dateString);
		}
	}

	public Attendance markAttendance(String employeeId, String date, String adminPunchReason) {
		Optional<Attendance> existingAttendance = attendanceRepository.findByEmployeeIdAndDate(employeeId, date);

		if (existingAttendance.isPresent()) {
			// If attendance already exists, return the existing attendance.
			return existingAttendance.get();
		} else {
			// Fetch the employee entity using employeeId
			Optional<EmployeeRegEntity> employeeOpt = employeeRepo.findByEmployeeId(employeeId);

			if (employeeOpt.isPresent()) {
				EmployeeRegEntity employee = employeeOpt.get();

				// Create a new attendance record
				Attendance newAttendance = new Attendance();
				newAttendance.setEmpId(employee.getEmpId());
				newAttendance.setEmployeeId(employeeId);
				newAttendance.setDate(date);
				newAttendance.setEmployee(employee);
				newAttendance.setWorkStatus(employee.getWorkStatus());
				newAttendance.setManagers(employee.getManager());
				newAttendance.setAdminPunchReason(adminPunchReason);

				// Get the current time and add 6 hours 30 minutes
				// Get current server time in IST (Asia/Kolkata)
			    ZonedDateTime indiaTime = ZonedDateTime.now(ZoneId.of("Asia/Kolkata"));
			    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a");
			    String checkInTime = indiaTime.format(formatter);

				newAttendance.setCheckIn(checkInTime); // Store as String

				newAttendance.setFirstName(employee.getFirstName());
				newAttendance.setLastName(employee.getLastName());
				newAttendance.setNumberOfHours(8);

				// Save the new attendance record
				return attendanceRepository.save(newAttendance);
			} else {
				throw new EntityNotFoundException("Employee not found with ID: " + employeeId);
			}
		}
	}
	
	//MANAGERT
	public Attendance markAttendanceManager(String employeeId, String date, String adminPunchReason) {
		Optional<Attendance> existingAttendance = attendanceRepository.findByEmployeeIdAndDate(employeeId, date);

		if (existingAttendance.isPresent()) {
			// If attendance already exists, return the existing attendance.
			return existingAttendance.get();
		} else {
			// Fetch the employee entity using employeeId
			Optional<Managers> employeeOpt = managerRepo.findByEmployeeId(employeeId);

			if (employeeOpt.isPresent()) {
				Managers employee = employeeOpt.get();

				// Create a new attendance record
				Attendance newAttendance = new Attendance();
				newAttendance.setEmpId(employee.getmId());
				newAttendance.setEmployeeId(employeeId);
				newAttendance.setDate(date);
				newAttendance.setWorkStatus(employee.getWorkStatus());
				newAttendance.setManagers(employee);
				newAttendance.setAdminPunchReason(adminPunchReason);

				// Get the current time and add 6 hours 30 minutes
				// Get current server time in IST (Asia/Kolkata)
			    ZonedDateTime indiaTime = ZonedDateTime.now(ZoneId.of("Asia/Kolkata"));
			    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a");
			    String checkInTime = indiaTime.format(formatter);

				newAttendance.setCheckIn(checkInTime); // Store as String

				newAttendance.setFirstName(employee.getFirstName());
				newAttendance.setLastName(employee.getLastName());
				newAttendance.setNumberOfHours(8);

				// Save the new attendance record
				return attendanceRepository.save(newAttendance);
			} else {
				throw new EntityNotFoundException("Employee not found with ID: " + employeeId);
			}
		}
	}

	public Attendance markHalfDay(String employeeIdOrManagerId, String date, String adminPunchReason) {
		Optional<Attendance> existingAttendance = attendanceRepository.findByEmployeeIdAndDate(employeeIdOrManagerId, date);

		if (existingAttendance.isPresent()) {
			// If attendance already exists, return it
			return existingAttendance.get();
		} else {
			// First try to find as employee
			Optional<EmployeeRegEntity> empOpt = employeeRepo.findByEmployeeId(employeeIdOrManagerId);
			if (empOpt.isPresent()) {
				EmployeeRegEntity emp = empOpt.get();

				Attendance att = new Attendance();
				att.setEmpId(emp.getEmpId());
				att.setEmployeeId(employeeIdOrManagerId);
				att.setDate(date);
				att.setEmployee(emp);
				att.setWorkStatus(emp.getWorkStatus());
				att.setManagers(emp.getManager());
				att.setOrganisation(emp.getOrganisation());
				att.setAdminPunchReason(adminPunchReason);
				att.setStatus("Admin");

				ZonedDateTime indiaTime = ZonedDateTime.now(ZoneId.of("Asia/Kolkata"));
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a");
				String checkInTime = indiaTime.format(formatter);

				att.setCheckIn(checkInTime);
				att.setFirstName(emp.getFirstName());
				att.setLastName(emp.getLastName());
				att.setNumberOfHours(2);

				return attendanceRepository.save(att);
			}

			// Else try to find as manager
			Optional<Managers> mgrOpt = managerRepo.findByEmployeeId(employeeIdOrManagerId);
			if (mgrOpt.isPresent()) {
				Managers mgr = mgrOpt.get();

				Attendance att = new Attendance();
				att.setEmployeeId(employeeIdOrManagerId);
				att.setDate(date);
				att.setManagers(mgr);
				att.setWorkStatus(mgr.getWorkStatus());
				att.setOrganisation(mgr.getOrganisation());
				att.setAdminPunchReason(adminPunchReason);
				att.setStatus("Admin");

				ZonedDateTime indiaTime = ZonedDateTime.now(ZoneId.of("Asia/Kolkata"));
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a");
				String checkInTime = indiaTime.format(formatter);

				att.setCheckIn(checkInTime);
				att.setFirstName(mgr.getFirstName());
				att.setLastName(mgr.getLastName());
				att.setNumberOfHours(2);

				return attendanceRepository.save(att);
			}

			// Neither employee nor manager found
			throw new RuntimeException("Employee or Manager not found with ID: " + employeeIdOrManagerId);
		}
	}


	//////////// full day count ///////////
	public long countAttendanceByMonthAndYearPresent(EmployeeRegEntity employee, int year, int month) {
		LocalDate startDate = LocalDate.of(year, month, 1);
		LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

		// Filter by numberOfHours > 4
		return attendanceRepository.countByEmployeeAndDateBetweenAndNumberOfHoursGreaterThan(employee,
				startDate.format(DATE_FORMATTER), endDate.format(DATE_FORMATTER), 4);
	}

	///////////////// Half day count //////////////////
	public long countHalfDaysAttendance(String employeeId, int year, int month) {
		LocalDate startDate = LocalDate.of(year, month, 1);
		LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

		// Filter by numberOfHours <= 4
		return attendanceRepository.countByEmployeeIdAndDateBetweenAndNumberOfHoursLessThanEqual(employeeId,
				startDate.format(DATE_FORMATTER), endDate.format(DATE_FORMATTER), 4);
	}


	public long countAttendanceByMonthAndYearPresentForManager(Managers manager, int year, int month) {
		LocalDate startDate = LocalDate.of(year, month, 1);
		LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
		return attendanceRepository.countByManagersAndDateBetweenAndNumberOfHoursGreaterThan(
				manager, startDate.format(DATE_FORMATTER), endDate.format(DATE_FORMATTER), 4);
	}

	public long countHalfDaysAttendanceForManager(Long mId, int year, int month) {

		Managers manager = managerRepo.findById(mId).orElse(null);
		LocalDate startDate = LocalDate.of(year, month, 1);
		LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
		return attendanceRepository.countByManagersAndDateBetweenAndNumberOfHoursLessThanEqual(
				manager, startDate.format(DATE_FORMATTER), endDate.format(DATE_FORMATTER), 4);
	}



	public byte[] compressImage(MultipartFile imageFile) throws IOException {
		BufferedImage image = ImageIO.read(imageFile.getInputStream());
		ByteArrayOutputStream compressedImageStream = new ByteArrayOutputStream();

		ImageWriter jpgWriter = ImageIO.getImageWritersByFormatName("jpg").next();
		ImageWriteParam jpgWriteParam = jpgWriter.getDefaultWriteParam();
		jpgWriteParam.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);

		float quality = 0.5f; // Start with medium compression
		byte[] compressedBytes;

		do {
			compressedImageStream.reset(); // Clear previous attempt
			jpgWriteParam.setCompressionQuality(quality);

			try (ImageOutputStream outputStream = ImageIO.createImageOutputStream(compressedImageStream)) {
				jpgWriter.setOutput(outputStream);
				jpgWriter.write(null, new javax.imageio.IIOImage(image, null, null), jpgWriteParam);
			}
			compressedBytes = compressedImageStream.toByteArray();

			if (compressedBytes.length > 500 * 1024) { // If still above 500KB, reduce quality
				quality -= 0.1f;
			}
		} while (compressedBytes.length > 500 * 1024 && quality > 0.1f);

		jpgWriter.dispose();
		return compressedBytes;
	}

	public Attendance convertToFullDay(String employeeId, String formattedDate, String adminPunchReason) {

		Attendance existingAttendance = attendanceRepository.findByEmployeeIdAndDate(employeeId, formattedDate)
				.orElse(null);

		if (existingAttendance != null) {
			existingAttendance.setNumberOfHours(8);
			existingAttendance.setStatus("Admin");
			existingAttendance.setAdminPunchReason(adminPunchReason);
			existingAttendance.setOrganisation(existingAttendance.getOrganisation());
			attendanceRepository.save(existingAttendance);

			return existingAttendance;
		}
		return null;
	}

//	public List<EmployeeRegEntityDto> getEmployeesListWithoutCheckIn(String startDate, String endDate, long orgId) {
//		List<LocalDate> dateRange = getDateRange(LocalDate.parse(startDate), LocalDate.parse(endDate));
//		OrganisationEntity org = orgRepo.findById(orgId).orElse(null);
//		List<EmployeeRegEntity> employees = attendanceRepository
//				.findEmployeesWithoutCheckInBetweenDatesAndOrganisation(startDate, endDate, org);
//
//		List<EmployeeRegEntityDto> employeeDtos = new ArrayList<>();
//		for (EmployeeRegEntity employee : employees) {
//			List<String> absentDates = getAbsentDatesForEmployee(employee.getEmpId(), dateRange);
//			EmployeeRegEntityDto dto = convertToDto(employee, absentDates);
//			employeeDtos.add(dto);
//		}
//		return employeeDtos;
//	}

	public List<EmployeeRegEntityDto> getEmployeesListWithoutCheckIn(String startDate, String endDate, long orgId,
		            String workStatus) {
		List<LocalDate> dateRange = getDateRange(LocalDate.parse(startDate), LocalDate.parse(endDate));
		OrganisationEntity org = orgRepo.findById(orgId).orElse(null);
		
		List<EmployeeRegEntityDto> dtos = new ArrayList<>();
		
		// === EMPLOYEES ===
		List<EmployeeRegEntity> employees;
		if (workStatus == null || workStatus.isEmpty()) {
		employees = employeeRepo.findAllByOrganisation(org);
		} else {
		employees = employeeRepo.findAllByOrganisationAndWorkStatus(org, workStatus);
		}
		
		for (EmployeeRegEntity employee : employees) {
		List<String> absentDates = getAbsentDatesForEmployee(employee.getEmpId(), dateRange);
		if (!absentDates.isEmpty()) {
		EmployeeRegEntityDto dto = convertToDto(employee, absentDates);
		dtos.add(dto);
		}
		}
		
		// === MANAGERS ===
		List<Managers> managers;
		if (workStatus == null || workStatus.isEmpty()) {
		managers = managerRepo.findAllByOrganisation(org);
		} else {
		managers = managerRepo.findAllByOrganisationAndWorkStatus(org, workStatus);
		}
		
		for (Managers manager : managers) {
		List<String> absentDates = getAbsentDatesForManager(manager.getmId(), dateRange);
		if (!absentDates.isEmpty()) {
		EmployeeRegEntityDto dto = convertToDto(manager, absentDates);  // Overloaded convertToDto for Managers
		dtos.add(dto);
		}
		}
		
		return dtos;
		}
	
	private EmployeeRegEntityDto convertToDto(Managers manager, List<String> absentDates) {
	    EmployeeRegEntityDto dto = new EmployeeRegEntityDto();

	    dto.setEmpId(manager.getmId());
	    dto.setFirstName(manager.getFirstName());
	    dto.setLastName(manager.getLastName());
	    dto.setEmployeeId(manager.getEmployeeId());
	    dto.setEmailId(manager.getEmailId());
	
	    dto.setWorkStatus(manager.getWorkStatus());
	    
	    dto.setAbsentDates(absentDates);

	    return dto;
	}

	
	private List<String> getAbsentDatesForManager(long empId, List<LocalDate> dateRange) {
	    List<String> absentDates = new ArrayList<>();

	    for (LocalDate date : dateRange) {
	        boolean isPresent = attendanceRepository.existsByIdAndDate(empId, date.toString());
	        if (!isPresent) {
	            absentDates.add(date.toString());
	        }
	    }

	    return absentDates;
	}


	// Manager B/w dates...
	public List<EmployeeRegEntityDto> getEmployeesListWithoutCheckInBasedOnManager(String startDate, String endDate,
			long orgId, long mId, String workStatus) {
		List<LocalDate> dateRange = getDateRange(LocalDate.parse(startDate), LocalDate.parse(endDate));
		OrganisationEntity org = orgRepo.findById(orgId).orElse(null);
		Managers manager = managerRepo.findById(mId).orElse(null);

		List<EmployeeRegEntity> employees;

		if (workStatus == null || workStatus.isEmpty()) {
			employees = employeeRepo.findAllByManagerAndOrganisation(manager, org);
		} else {
			employees = employeeRepo.findAllByManagerAndOrganisationAndWorkStatus(manager, org, workStatus);
		}

		List<EmployeeRegEntityDto> employeeDtos = new ArrayList<>();
		for (EmployeeRegEntity employee : employees) {
			List<String> absentDates = getAbsentDatesForEmployee(employee.getEmpId(), dateRange);
			EmployeeRegEntityDto dto = convertToDto(employee, absentDates);
			employeeDtos.add(dto);
		}
		return employeeDtos;
	}

	private List<LocalDate> getDateRange(LocalDate startDate, LocalDate endDate) {
		List<LocalDate> dates = new ArrayList<>();
		while (!startDate.isAfter(endDate)) {
			dates.add(startDate);
			startDate = startDate.plusDays(1);
		}
		return dates;
	}

	private List<String> getAbsentDatesForEmployee(Long empId, List<LocalDate> dateRange) {
		List<String> absentDates = new ArrayList<>();
		for (LocalDate date : dateRange) {
			boolean isPresent = attendanceRepository.isEmployeeCheckedIn(empId, date.toString());
			if (!isPresent) {
				absentDates.add(date.toString());
			}
		}
		return absentDates;
	}

	private EmployeeRegEntityDto convertToDto(EmployeeRegEntity employee, List<String> absentDates) {
		EmployeeRegEntityDto dto = new EmployeeRegEntityDto();
		dto.setEmpId(employee.getEmpId());
		dto.setFirstName(employee.getFirstName() +" " + employee.getLastName());
		//dto.setLastName(employee.getLastName());
		dto.setEmployeeId(employee.getEmployeeId());
		dto.setEmailId(employee.getEmailId());
		dto.setStatus("Absent");
		dto.setWorkStatus(employee.getWorkStatus());// Or derive the status dynamically
		dto.setProfilePic(employee.getProfilePic());
		dto.setAbsentDates(absentDates); // Set the absent dates
		return dto;
	}

	public AttendanceDto timeUpdate(Long attendanceId, String checkIn, String checkOut) {
		Attendance attendance = attendanceRepository.findById(attendanceId).orElse(null);
		System.out.println("checkin time :" + checkIn);
		System.out.println("checkin time :" + checkOut);
		if (attendance != null) {
			attendance.setCheckIn(checkIn);
			attendance.setCheckOut(checkOut);
			attendanceRepository.save(attendance);
		}
		return convertToDto(attendance);
	}

	private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

	// Runs every 15 minutes
//	@Scheduled(cron = "0 */10 * * * *")
//	public void checkMissedPunchIns() {
//		LocalDate today = LocalDate.now();
//		String todayString = today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
//
//		List<EmployeeRegEntity> allEmployees = employeeRepo.findAll();
//
//		for (EmployeeRegEntity emp : allEmployees) {
//			String shiftStartStr = emp.getShift();
//			if (shiftStartStr == null || emp.getWorkStatus() == null
//					|| !(emp.getWorkStatus().equals("WFO") || emp.getWorkStatus().equals("WFH")))
//				continue;
//
//			try {
//				// Parse shift start time and add 20 minutes
//				LocalTime shiftStartTime = LocalTime.parse(shiftStartStr, TIME_FORMATTER);
//				LocalTime shiftDeadline = shiftStartTime.plusMinutes(20);
//
//				// Get current time in IST
//				LocalTime currentTime = LocalTime.now(ZoneId.of("Asia/Kolkata"));
//
//				// Check if current time passed deadline
//				if (currentTime.isAfter(shiftDeadline)) {
//					// Check if already checked in
//					Attendance attendance = attendanceRepository.findByEmployeeAndDate(emp, todayString);
//					if (attendance == null) {
//						// Not yet checked in => Send alert email
//						String to = emp.getEmailId();
//						String subject = "Missed Check-In Alert";
//						String body = "Dear " + emp.getFirstName() + ",\n\n"
//								+ "You have not checked in yet. Your shift started at " + shiftStartStr
//								+ ". Please check in as soon as possible.\n\nRegards,\nHR Team";
//
//						emailservice.attendanceRemainder(to, subject, body);
//					}
//				}
//
//			} catch (Exception e) {
//				System.err.println("Error processing employee: " + emp.getEmployeeId() + ", error: " + e.getMessage());
//			}
//		}
//	}

}