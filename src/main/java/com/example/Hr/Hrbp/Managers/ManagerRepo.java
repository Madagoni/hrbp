package com.example.Hr.Hrbp.Managers;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeDTO;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntity;
import com.example.Hr.Hrbp.LeaveRequest.LeaveRequestEntity;
import com.example.Hr.Hrbp.Organisation.OrganisationEntity;

@Repository
public interface ManagerRepo extends JpaRepository<Managers, Long> {

	boolean existsByEmailId(String emailId);

	boolean existsByContactNumber1(String contactNumber1);

	@Query(value = "SELECT MAX(CAST(SUBSTRING(employee_id, LENGTH(:companyPrefix) + 2) AS UNSIGNED)) "
			+ "FROM managers WHERE employee_id LIKE CONCAT(:companyPrefix, '-%')", nativeQuery = true)
	Integer findMaxEmployeeIdByPrefix(@Param("companyPrefix") String companyPrefix);

	Optional<Managers> findByEmailId(String email);

	List<Managers> findAllByOrganisation(OrganisationEntity org);

	Optional<Managers> findByEmployeeId(String employeeId);

	 @Query("SELECT COUNT(e) FROM Managers e WHERE e.organisation.id = :organisationId")
	    long countByOrganisationId(@Param("organisationId") long orgId);
	 
	 
//	 @Query("SELECT m FROM Managers m WHERE m.organisation = :org AND m NOT IN " +
//		       "(SELECT a.managers FROM Attendance a WHERE a.date = :date AND a.organisation = :org)")
//		List<Managers> findManagersWithoutCheckInDateAndOrganisation(@Param("date") String date,
//		                                                             @Param("org") OrganisationEntity organisation);

//	@Query("SELECT m FROM Managers m " +
//			"WHERE m.organisation = :org " +
//			"AND m NOT IN (SELECT a.managers FROM Attendance a WHERE a.date = :date AND a.organisation = :org) " +
//			"AND m.role = 'MANAGERS'")
//	List<Managers> findManagersWithoutCheckInDateAndOrganisation(
//			@Param("date") String date,
//			@Param("org") OrganisationEntity organisation);
//@Query("SELECT m FROM Managers m " +
//		"WHERE m.organisation = :org " +
//		"AND m.role = 'MANAGERS' " +  // plural here to match DB
//		"AND m NOT IN (SELECT a.managers FROM Attendance a WHERE a.date = :date AND a.organisation = :org)")
//List<Managers> findManagersWithoutCheckInDateAndOrganisation(
//		@Param("date") String date,
//		@Param("org") OrganisationEntity organisation);

//	@Query("SELECT m FROM Managers m " +
//			"WHERE m.organisation = :org " +
//			"AND m.role = 'MANAGERS' " +
//			"AND NOT EXISTS ( " +
//			"  SELECT a FROM Attendance a " +
//			"  WHERE a.managers = m AND a.date = :date AND a.organisation = :org " +
//			")")
//	List<Managers> findManagersWithoutCheckInDateAndOrganisation(
//			@Param("date") String date,
//			@Param("org") OrganisationEntity organisation);

//	@Query("SELECT m FROM Managers m LEFT JOIN Attendance a ON a.managers = m AND a.date = :date AND a.organisation = :org " +
//			"WHERE m.organisation = :org AND m.role = 'MANAGERS' AND a IS NULL")
//	List<Managers> findManagersWithoutCheckInDateAndOrganisation(
//			@Param("date") String date,
//			@Param("org") OrganisationEntity organisation);

	@Query("SELECT m FROM Managers m " +
			"WHERE m.organisation = :org " +
			"AND m.role = 'MANAGERS' " +
			"AND NOT EXISTS ( " +
			"  SELECT a FROM Attendance a " +
			"  WHERE a.managers = m AND a.date = :date AND a.organisation = :org " +
			")")
	List<Managers> findManagersWithoutCheckInDateAndOrganisation(
			@Param("date") String date,
			@Param("org") OrganisationEntity organisation);





//


//	@Query("SELECT m FROM Managers m WHERE m.workStatus = :workStatus AND m.organisation = :org AND m NOT IN " +
//		       "(SELECT a.managers FROM Attendance a WHERE a.date = :date AND a.organisation = :org)")
//		List<Managers> findManagersWithoutCheckInDateAndOrganisationAndWorkStatus(@Param("date") String date,
//		                                                                           @Param("org") OrganisationEntity organisation,
//		                                                                           @Param("workStatus") String workStatus);

	@Query("SELECT m FROM Managers m " +
			"WHERE m.organisation = :org " +
			"AND m.workStatus = :workStatus " +
			"AND m NOT IN (SELECT a.managers FROM Attendance a WHERE a.date = :date AND a.organisation = :org) " +
			"AND m.role = 'MANAGERS'")
	List<Managers> findManagersWithoutCheckInDateAndOrganisationAndWorkStatus(
			@Param("date") String date,
			@Param("org") OrganisationEntity organisation,
			@Param("workStatus") String workStatus);

	List<Managers> findAllByOrganisationAndWorkStatus(OrganisationEntity org, String workStatus);

		void deleteByEmployeeId(String employeeId);




//	List<EmployeeDTO> getAllByManager(Managers manager);

}
