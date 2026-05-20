package com.example.Hr.Hrbp.PaySlip;


import com.example.Hr.Hrbp.Organisation.OrganisationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface PaySlipRepo extends JpaRepository<PaySlipEntity, Integer>{

	
    PaySlipEntity findByEmployeeId(String employeeId);
    
    @Query("SELECT p FROM PaySlipEntity p WHERE p.employeeId = :employeeId AND MONTH(p.generatedDate) = :month AND YEAR(p.generatedDate) = :year")
    PaySlipEntity findByEmployeeIdAndGeneratedDateMonthAndYear(@Param("employeeId") String employeeId, @Param("month") int month, @Param("year") int year);

    @Query("SELECT p FROM PaySlipEntity p WHERE p.employeeId = :managerId AND MONTH(p.generatedDate) = :month AND YEAR(p.generatedDate) = :year")
    PaySlipEntity findByManagerIdAndGeneratedDateMonthAndYear(@Param("managerId") String managerId,
                                                              @Param("month") int month,
                                                              @Param("year") int year);


    @Query("SELECT p FROM PaySlipEntity p WHERE YEAR(p.generatedDate) = :year AND MONTH(p.generatedDate) = :month AND p.organisation = :organisation")
    List<PaySlipEntity> findByGeneratedDateMonthAndYearAndOrganisation(
            @Param("month") int month, 
            @Param("year") int year,
            @Param("organisation") OrganisationEntity organisation);

    long count();


}
