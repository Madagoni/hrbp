package com.example.Hr.Hrbp.Organisation;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntity;

@Repository
public interface OrganisationRepository extends JpaRepository<OrganisationEntity,Long>{
	boolean existsByCompanyEmailId(String companyEmailId);
	
	
	Optional<OrganisationEntity> findByCompanyEmailId(String companyEmailId);


	boolean existsByPrimaryContact(String primaryContact);


	boolean existsByCompanyName(String companyName);

	// Query to fetch the latest Organization specifically for organizations
	@Query("SELECT o.organizationId FROM OrganisationEntity o ORDER BY o.organizationId DESC")
	List<String> findUserRoleIdByRole(Pageable pageable);


	


	

}
