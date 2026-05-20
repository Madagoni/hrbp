package com.example.Hr.Hrbp.Holiday;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Hr.Hrbp.Organisation.OrganisationEntity;

@Repository
public interface HolidayRepo extends JpaRepository<HolidayCalender, Long>{

	HolidayCalender findByHolidayDate(String todayString);

	List<HolidayCalender> findAllByOrganisation(OrganisationEntity org);

	HolidayCalender findByHolidayDateAndOrganisation(String todayString, OrganisationEntity org);

	  @Query("SELECT h.holidayDate FROM HolidayCalender h WHERE h.holidayDate BETWEEN :start AND :end")
	    List<String> findHolidaysBetweenDates(@Param("start") String start, @Param("end") String end);

}
