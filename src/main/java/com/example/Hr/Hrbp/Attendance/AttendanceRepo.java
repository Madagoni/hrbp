package com.example.Hr.Hrbp.Attendance;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntity;
import com.example.Hr.Hrbp.Managers.Managers;
import com.example.Hr.Hrbp.Organisation.OrganisationEntity;

import jakarta.transaction.Transactional;

public interface AttendanceRepo extends JpaRepository<Attendance, Long> {
	Attendance findByEmployeeAndDate(EmployeeRegEntity employee, String date);
	Attendance findByManagersAndDate(Managers employee, String date);


	// This method returns a list of employees for a specific date
	List<Attendance> findByDate(String date);

	// The count query for distinct employees on a specific date
	@Query("SELECT COUNT(DISTINCT a.employee) FROM Attendance a WHERE a.date = :date")
	long countDistinctEmployeesByDate(@Param("date") String date);

	List<Attendance> findByEmployee(EmployeeRegEntity employee);

	List<Attendance> findByEmployeeIdAndDateStartingWithAndNumberOfHoursGreaterThan(String employeeId, String datePrefix,
			long numberOfHours);

	List<Attendance> findByEmployeeIdAndDateStartingWithAndNumberOfHoursLessThanEqual(String employeeId, String datePrefix,
			long numberOfHours);

//	 @Query("SELECT COUNT(DISTINCT a.employee) FROM Attendance a WHERE a.date = :date")
//	 long countDistinctEmployeesByDate(@Param("date") String date);

	// Count attendance records by employee and date range
	long countByEmployeeAndDateBetween(EmployeeRegEntity employee, String startDate, String endDate);

	long countByEmployeeAndDateBetweenAndNumberOfHoursGreaterThan(EmployeeRegEntity employee, String startDate,
			String endDate, long minHours);

	@Query("SELECT COUNT(a) FROM Attendance a WHERE a.employeeId = :employeeId AND a.date BETWEEN :startDate AND :endDate AND a.numberOfHours <= :maxHours")
	long countByEmployeeIdAndDateBetweenAndNumberOfHoursLessThanEqual(
	    @Param("employeeId") String employeeId,
	    @Param("startDate") String startDate,
	    @Param("endDate") String endDate,
	    @Param("maxHours") long maxHours
	);

	// Query to find employees who haven't checked in on the specified date

	// Find attendance by employeeId and date (where date is a String)
	Optional<Attendance> findByEmployeeIdAndDate(String employeeId, String date);

	// Delete attendance by employeeId and date (where date is a String)
	@Transactional
	void deleteByEmployeeIdAndDate(String employeeId, String date);

	// long countDistinctByEmployeeIdAndYearAndMonth(@Param("employeeId") Long
	// employeeId, @Param("year") int year, @Param("month") int month);
	List<Attendance> findByDateBetween(String start, String end);

	@Query("SELECT e FROM EmployeeRegEntity e WHERE e.organisation = :organisation AND e.empId NOT IN "
			+ "(SELECT a.employee.empId FROM Attendance a WHERE a.date BETWEEN :startDate AND :endDate AND a.checkIn IS NOT NULL)")
	List<EmployeeRegEntity> findEmployeesWithoutCheckInBetweenDatesAndOrganisation(@Param("startDate") String startDate,
			@Param("endDate") String endDate, @Param("organisation") OrganisationEntity organisation);

	// Manager
	@Query("SELECT e FROM EmployeeRegEntity e WHERE e.organisation = :organisation AND e.manager = :manager AND  e.empId NOT IN "
			+ "(SELECT a.employee.empId FROM Attendance a WHERE a.date BETWEEN :startDate AND :endDate AND a.checkIn IS NOT NULL)")
	List<EmployeeRegEntity> findEmployeesWithoutCheckInBetweenDatesAndOrganisationBasedOnManager(
			@Param("startDate") String startDate, @Param("endDate") String endDate,
			@Param("organisation") OrganisationEntity organisation, @Param("manager") Managers manager);
    //MANAGER WITH WORK STATUS
	@Query("SELECT e FROM EmployeeRegEntity e WHERE e.organisation = :organisation AND e.manager = :manager  AND e.workStatus = :workStatus AND  e.empId NOT IN "
			+ "(SELECT a.employee.empId FROM Attendance a WHERE a.date BETWEEN :startDate AND :endDate AND a.checkIn IS NOT NULL)")
	List<EmployeeRegEntity> findEmployeesWithoutCheckInBetweenDatesAndOrganisationBasedOnManagerWithWorkStatus(
			@Param("startDate") String startDate, @Param("endDate") String endDate,
			@Param("organisation") OrganisationEntity organisation, @Param("manager") Managers manager,@Param("workStatus") String workStatus);

	
	@Query("SELECT COUNT(a) > 0 FROM Attendance a WHERE a.employee.empId = :empId AND a.date = :date AND a.checkIn IS NOT NULL")
	boolean isEmployeeCheckedIn(@Param("empId") Long empId, @Param("date") String date);

	List<EmployeeRegEntity> findByDateAndOrganisation(String date, OrganisationEntity orgId);

	List<Attendance> findByDateBetweenAndOrganisation(String start, String end, OrganisationEntity org);
	List<Attendance> findByDateBetweenAndOrganisationAndWorkStatus(String start, String end, OrganisationEntity org,String workStatus);


	List<Attendance> findByDateBetweenAndOrganisationAndManagers(String start, String end, OrganisationEntity org,
			Managers managers);

	List<Attendance> findByDateBetweenAndOrganisationAndManagersAndWorkStatus(String start, String end,
			OrganisationEntity org, Managers managers, String workStatus);

	long countDistinctEmployeesByDateAndOrganisation(String date, OrganisationEntity org);

	// MANAGER

	long countDistinctEmployeeByDateAndOrganisationAndManagersAndEmployeeIsNotNull(
			String date, OrganisationEntity organisation, Managers managers
	);

	List<Attendance> findAllByDateAndOrganisation(String date, OrganisationEntity orgId);
	List<Attendance> findAllByDateAndOrganisationAndWorkStatus(String date, OrganisationEntity orgId,String workStatus);


	// For Manager
	List<Attendance> findAllByDateAndOrganisationAndManagers(String date, OrganisationEntity orgId, Managers managers);

	// For Manager With WFH
	List<Attendance> findAllByDateAndOrganisationAndManagersAndWorkStatus(String date, OrganisationEntity orgId,
			Managers managers, String workStatus);

//	@Query("SELECT e FROM EmployeeRegEntity e WHERE e.workStatus = :workStatus AND e.organisation = :org AND e.employeeId NOT IN " +
//		       "(SELECT a.employeeId FROM Attendance a WHERE a.date = :date AND a.organisation = :org)")
//		List<EmployeeRegEntity> findEmployeesWithoutCheckInDateAndOrganisationAndWorkStatus(@Param("date") String date,
//		                                                                                    @Param("org") OrganisationEntity organisation,
//		                                                                                    @Param("workStatus") String workStatus);

	@Query("SELECT e FROM EmployeeRegEntity e " +
			"WHERE e.organisation = :org " +
			"AND e.workStatus = :workStatus " +
			"AND e.employeeId NOT IN (SELECT a.employeeId FROM Attendance a WHERE a.date = :date AND a.organisation = :org) " +
			"AND e.role = 'EMPLOYEE'")
	List<EmployeeRegEntity> findEmployeesWithoutCheckInDateAndOrganisationAndWorkStatus(
			@Param("date") String date,
			@Param("org") OrganisationEntity organisation,
			@Param("workStatus") String workStatus);

//	@Query("SELECT e FROM EmployeeRegEntity e WHERE e.organisation = :org AND e.employeeId NOT IN " +
//		       "(SELECT a.employeeId FROM Attendance a WHERE a.date = :date AND a.organisation = :org)")
//		List<EmployeeRegEntity> findEmployeesWithoutCheckInDateAndOrganisation(@Param("date") String date,
//		                                                                       @Param("org") OrganisationEntity organisation);

//	@Query("SELECT e FROM EmployeeRegEntity e " +
//			"WHERE e.organisation = :org " +
//			"AND e.employeeId NOT IN (SELECT a.employeeId FROM Attendance a WHERE a.date = :date AND a.organisation = :org) " +
//			"AND e.role = 'EMPLOYEE'")
//	List<EmployeeRegEntity> findEmployeesWithoutCheckInDateAndOrganisation(
//			@Param("date") String date,
//			@Param("org") OrganisationEntity organisation);

	@Query("SELECT e FROM EmployeeRegEntity e " +
			"WHERE e.organisation = :org " +
			"AND e.role = 'EMPLOYEE' " +
			"AND NOT EXISTS ( " +
			"  SELECT a FROM Attendance a " +
			"  WHERE a.employee = e AND a.date = :date AND a.organisation = :org " +
			")")
	List<EmployeeRegEntity> findEmployeesWithoutCheckInDateAndOrganisation(
			@Param("date") String date,
			@Param("org") OrganisationEntity organisation);




	// Manager
// Without workStatus
	@Query("""
    SELECT e FROM EmployeeRegEntity e 
    WHERE e.organisation = :org 
      AND e.manager = :manager 
      AND e.role = 'EMPLOYEE' 
      AND e NOT IN (
        SELECT a.employee FROM Attendance a 
        WHERE a.date = :date AND a.organisation = :org AND a.employee IS NOT NULL
      )
""")
	List<EmployeeRegEntity> findEmployeesWithoutCheckInDateAndOrganisationBasedOnManager(
			@Param("date") String date,
			@Param("org") OrganisationEntity organisation,
			@Param("manager") Managers manager);

//	@Query("SELECT e FROM EmployeeRegEntity e WHERE e.organisation = :org AND e NOT IN "
//			+ "(SELECT a.employee FROM Attendance a WHERE a.date = :date AND a.organisation = :org) AND e.manager = :manager")
//	List<EmployeeRegEntity> findEmployeesWithoutCheckInDateAndOrganisationBasedOnManager(@Param("date") String date,
//			@Param("org") OrganisationEntity organisation, @Param("manager") Managers managers);

	// Manager WithWorkStatus
// With workStatus filter
	@Query("""
    SELECT e FROM EmployeeRegEntity e 
    WHERE e.organisation = :org 
      AND e.manager = :manager 
      AND e.role = 'EMPLOYEE' 
      AND e.workStatus = :workStatus 
      AND e NOT IN (
        SELECT a.employee FROM Attendance a 
        WHERE a.date = :date AND a.organisation = :org AND a.employee IS NOT NULL
      )
""")
	List<EmployeeRegEntity> findEmployeesWithoutCheckInDateAndOrganisationBasedOnManagerWithWorkStatus(
			@Param("date") String date,
			@Param("org") OrganisationEntity organisation,
			@Param("manager") Managers manager,
			@Param("workStatus") String workStatus);

//	@Query("SELECT e FROM EmployeeRegEntity e WHERE e.organisation = :org AND e NOT IN "
//			+ "(SELECT a.employee FROM Attendance a WHERE a.date = :date AND a.organisation = :org) AND e.manager = :manager AND e.workStatus = :workStatus ")
//	List<EmployeeRegEntity> findEmployeesWithoutCheckInDateAndOrganisationBasedOnManagerWithWorkStatus(
//			@Param("date") String date, @Param("org") OrganisationEntity organisation,
//			@Param("manager") Managers managers, @Param("workStatus") String workStatus);

	@Query("SELECT a.date FROM Attendance a WHERE a.employeeId = :employeeId AND a.date BETWEEN :startDate AND :endDate")
	List<String> findAttendanceDatesByEmployeeIdAndDateBetween(
	    @Param("employeeId") String employeeId,
	    @Param("startDate") String startDate,
	    @Param("endDate") String endDate
	);

	@Query("SELECT COUNT(a) FROM Attendance a WHERE a.empId = :empId AND a.date = :date AND a.organisation = :organisation")
	int countByEmpIdAndDateAndOrganisation(@Param("empId") Long empId, @Param("date") String date,
			@Param("organisation") OrganisationEntity organisation);

	Attendance findAllByEmployeeIdAndDate(String employeeId, String string);

	Attendance findByIdAndDate(Long attendanceId, String date);
	List<Attendance> findByEmployeeId(String employeeId);
	
	boolean existsByIdAndDate(long empId, String string);

	List<Attendance> findAllByDateAndOrganisationAndManagersAndEmployeeIsNotNull(String date, OrganisationEntity organisation, Managers managers);

	List<Attendance> findAllByDateAndOrganisationAndManagersAndWorkStatusAndEmployeeIsNotNull(String date, OrganisationEntity organisation, Managers managers, String workStatus);

	List<Attendance> findByDateBetweenAndOrganisationAndManagersAndEmployeeIsNotNull(String start, String end, OrganisationEntity org, Managers managers);

	List<Attendance> findByDateBetweenAndOrganisationAndManagersAndWorkStatusAndEmployeeIsNotNull(String start, String end, OrganisationEntity org, Managers managers, String workStatus);

	long countByManagersAndDateBetweenAndNumberOfHoursGreaterThan(Managers manager, String format, String format1, int i);

	long countByManagersAndDateBetweenAndNumberOfHoursLessThanEqual(Managers manager, String format, String format1, int i);
}
