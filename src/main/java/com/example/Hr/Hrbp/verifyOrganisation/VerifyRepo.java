package com.example.Hr.Hrbp.verifyOrganisation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;


@Repository
public interface VerifyRepo extends JpaRepository<VerifyOrg, Long>{
	@Transactional
	void deleteByCompanyEmailId(String companyEmailId);

}
