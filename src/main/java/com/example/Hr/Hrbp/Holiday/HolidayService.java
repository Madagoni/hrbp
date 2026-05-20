package com.example.Hr.Hrbp.Holiday;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.Hr.Hrbp.Organisation.OrganisationEntity;
import com.example.Hr.Hrbp.Organisation.OrganisationRepository;

import jakarta.transaction.Transactional;

@Service
public class HolidayService {
	
	@Autowired
	private HolidayRepo holidayRepo;
	
	@Autowired
	private OrganisationRepository orgRepo;
	
	public HolidayCalenderDto saveHoliday(String holidayName,String holidayDate,long orgId) {
		
		OrganisationEntity org =orgRepo.findById(orgId).orElse(null);
		HolidayCalender hc=new HolidayCalender();
		hc.setHolidayDate(holidayDate);
		hc.setHolidayName(holidayName);
		hc.setOrganisation(org);
		
		HolidayCalender holiday = holidayRepo.save(hc);
		 return convertToDto(holiday);
	}
	 
	public HolidayCalenderDto convertToDto(HolidayCalender holiday) {
		HolidayCalenderDto dto = new HolidayCalenderDto();
		dto.setHolidayDate(holiday.getHolidayDate());
		dto.setHolidayId(holiday.getHolidayId());
		dto.setHolidayName(holiday.getHolidayName());
		return dto;
	}
	
	
	
	@Transactional
	public void deleteHoliday(long holidayId) {
		holidayRepo.deleteById(holidayId);
	}
	
	
	

}
