package com.example.Hr.Hrbp.LeaveRequest;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntity;
import com.example.Hr.Hrbp.Managers.Managers;
import com.example.Hr.Hrbp.Organisation.OrganisationEntity;


@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequestEntity, Long> {
    List<LeaveRequestEntity> findByStatus(String status);


     @Query("SELECT l FROM LeaveRequestEntity l WHERE l.employee = :employee AND YEAR(l.startDate) = :year")
    List<LeaveRequestEntity> findByEmployeeAndYear(@Param("employee") EmployeeRegEntity employee, @Param("year") int year);

    @Query("SELECT l FROM LeaveRequestEntity l WHERE l.employee = :employee AND YEAR(l.startDate) = :year AND MONTH(l.startDate) = :month")
    List<LeaveRequestEntity> findByEmployeeAndYearAndMonth(@Param("employee") EmployeeRegEntity employee, @Param("year") int year, @Param("month") int month);

    @Query("SELECT l FROM LeaveRequestEntity l WHERE YEAR(l.startDate) = :year AND MONTH(l.startDate) = :month")
    List<LeaveRequestEntity> findAllByMonthAndYear(@Param("year") int year, @Param("month") int month);

    @Query("SELECT l FROM LeaveRequestEntity l WHERE YEAR(l.startDate) = :year")
    List<LeaveRequestEntity> findAllByYear(@Param("year") int year);

    @Query("SELECT l FROM LeaveRequestEntity l WHERE l.startDate = :date")
    List<LeaveRequestEntity> findAllByDate(@Param("date") LocalDate date);

    @Query("SELECT COUNT(lr) FROM LeaveRequestEntity lr WHERE lr.status = :status")
    long countByStatus(@Param("status") String status);

	List<LeaveRequestEntity> findByEmployeeId(String employeeId);


	List<LeaveRequestEntity> findByEmployeeAndStartDate(EmployeeRegEntity employee, LocalDate date);


	List<LeaveRequestEntity> findByEmployee(EmployeeRegEntity employee);
	
	@Query("SELECT COUNT(lr) FROM LeaveRequestEntity lr WHERE :date BETWEEN lr.startDate AND lr.endDate")
	long countByDateWithinRange(@Param("date") LocalDate date);

	@Query("SELECT l FROM LeaveRequestEntity l WHERE l.employee = :employee AND l.status = 'approved' AND YEAR(l.startDate) = :year AND MONTH(l.startDate) = :month")
	List<LeaveRequestEntity> findApprovedLeavesByEmployeeAndMonthAndYear(@Param("employee") EmployeeRegEntity employee, @Param("year") int year, @Param("month") int month);
	
	
	
	@Query("SELECT l FROM LeaveRequestEntity l WHERE l.employee = :employee AND l.status = 'approved' AND YEAR(l.startDate) = :year AND MONTH(l.startDate) = :month AND l.leaveType = :leaveType")
	List<LeaveRequestEntity> findApprovedLeavesByEmployeeAndMonthAndYearAndLeaveType(
	    @Param("employee") EmployeeRegEntity employee,
	    @Param("year") int year,
	    @Param("month") int month,
	    @Param("leaveType") String leaveType);
	
	
	  @Query("SELECT COALESCE(SUM(l.noOfDays), 0) " +
	           "FROM LeaveRequestEntity l " +
	           "WHERE l.employee = :employee " +
	           "AND (l.startDate BETWEEN :startDate AND :endDate " +
	           "OR (l.endDate IS NOT NULL AND l.endDate BETWEEN :startDate AND :endDate))")
	    long sumNoOfDaysByEmployeeAndDateRange(
	            @Param("employee") EmployeeRegEntity employee,
	            @Param("startDate") LocalDate startDate,
	            @Param("endDate") LocalDate endDate
	    );

	// ✅ Same logic for Manager
	@Query("SELECT COALESCE(SUM(l.noOfDays), 0) " +
			"FROM LeaveRequestEntity l " +
			"WHERE l.managers = :manager " +
			"AND (l.startDate BETWEEN :startDate AND :endDate " +
			"OR (l.endDate IS NOT NULL AND l.endDate BETWEEN :startDate AND :endDate))")
	long sumNoOfDaysByManagerAndDateRange(
			@Param("manager") Managers manager,
			@Param("startDate") LocalDate startDate,
			@Param("endDate") LocalDate endDate);


	@Query("SELECT COALESCE(SUM(l.noOfDays), 0) " +
		       "FROM LeaveRequestEntity l " +
		       "WHERE l.employee = :employee " +
		       "AND l.leaveType = :leaveType " +
		       "AND l.status = 'approved' " + // Adding the filter for approved status
		       "AND (l.startDate BETWEEN :startDate AND :endDate " +
		       "OR (l.endDate IS NOT NULL AND l.endDate BETWEEN :startDate AND :endDate))")
		long sumNoOfDaysByEmployeeAndLeaveTypeAndDateRange(
		        @Param("employee") EmployeeRegEntity employee,
		        @Param("leaveType") String leaveType,
		        @Param("startDate") LocalDate startDate,
		        @Param("endDate") LocalDate endDate
		);
	  
	  @Query("SELECT lr FROM LeaveRequestEntity lr WHERE lr.employee = :employee AND " +
		       "YEAR(lr.startDate) = :year AND MONTH(lr.startDate) = :month AND lr.status = :status")
		List<LeaveRequestEntity> findByEmployeeAndYearAndMonthAndStatus(
		        @Param("employee") EmployeeRegEntity employee, 
		        @Param("year") int year, 
		        @Param("month") int month,
		        @Param("status") String status);
	  
	  @Query("SELECT lr FROM LeaveRequestEntity lr WHERE lr.employee = :employee AND :today BETWEEN lr.startDate AND lr.endDate AND lr.status = 'Approved'")
	    List<LeaveRequestEntity> findApprovedLeaveByEmployeeAndDate(EmployeeRegEntity employee, LocalDate today);

	  @Query("SELECT lr FROM LeaveRequestEntity lr WHERE lr.managers = :managers AND :today BETWEEN lr.startDate AND lr.endDate AND lr.status = 'Approved'")
		List<LeaveRequestEntity> findApprovedLeaveByManagersAndDate(Managers managers, LocalDate today);

	List<LeaveRequestEntity> findAllByOrganisation(OrganisationEntity org);
	
	//Based On Manager
	List<LeaveRequestEntity> findAllByOrganisationAndManagers(OrganisationEntity org,Managers managers);

	// ✅ For Manager
	@Query("SELECT lr FROM LeaveRequestEntity lr " +
			"WHERE lr.managers = :manager " +
			"AND YEAR(lr.startDate) = :year " +
			"AND MONTH(lr.startDate) = :month " +
			"AND lr.status = :status")
	List<LeaveRequestEntity> findByManagerAndYearAndMonthAndStatus(
			@Param("manager") Managers manager,
			@Param("year") int year,
			@Param("month") int month,
			@Param("status") String status);

}
	

