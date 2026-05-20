package com.example.Hr.Hrbp.EmployeeRegistration;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Hr.Hrbp.Managers.Managers;
import com.example.Hr.Hrbp.Organisation.OrganisationEntity;

@Repository
public interface EmployeeRegRepository extends JpaRepository<EmployeeRegEntity,Long> {
	boolean existsByEmailId(String emailId);
	boolean existsByContactNumber1(String contactNumber1);
	
	Optional<EmployeeRegEntity> findByEmailId(String emailId);
	
	Optional<EmployeeRegEntity> findByEmployeeId(String employeeId);
	
	long count();
	
	@Query("SELECT MAX(CAST(SUBSTRING(e.employeeId, 5, LENGTH(e.employeeId)) AS int)) FROM EmployeeRegEntity e WHERE e.employeeId LIKE :prefix%")
	Integer findMaxEmployeeIdByPrefix(@Param("prefix") String prefix);


	List<EmployeeRegEntity> findByFirstName(String firstName);
	 @Query("SELECT COUNT(e) FROM EmployeeRegEntity e WHERE e.organisation.id = :organisationId")
	    long countByOrganisationId(@Param("organisationId") long orgId);
	 
	 List<EmployeeRegEntity> findByFirstNameAndManager(String firstName,Managers managers);
	 @Query("SELECT COUNT(e) FROM EmployeeRegEntity e WHERE e.organisation.id = :organisationId AND e.manager = :manager ")
	    long countByOrganisationIdAndManager(@Param("organisationId") long orgId,@Param("manager") Managers manager);
	 
	void deleteByEmployeeId(String employeeId);
	
	List<EmployeeRegEntity> findAllByOrganisation(OrganisationEntity organisation);
	List<EmployeeRegEntity> findAllByOrganisationAndWorkStatus(OrganisationEntity organisation,String workStatus);

	
	
	List<EmployeeRegEntity> findAllByManagerAndOrganisation(Managers manager,OrganisationEntity org);
	List<EmployeeRegEntity> findAllByManagerAndOrganisationAndWorkStatus(Managers manager, OrganisationEntity org,
			String workStatus);
}
