package com.example.Hr.Hrbp.Holiday;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.Hr.Hrbp.Organisation.OrganisationEntity;
import com.example.Hr.Hrbp.Organisation.OrganisationRepository;


@RestController
@RequestMapping(value="api/holiday")
public class HolidayController {
	
	@Autowired
	private HolidayService holidayService;
	
	@Autowired
	private HolidayRepo holidayRepo;
	@Autowired
	private OrganisationRepository orgRepo;
	
	
	@PostMapping("/save/{holidayName}/{holidayDate}/{orgId}")
	public HolidayCalenderDto saveHolidays(@PathVariable String holidayName,@PathVariable String holidayDate,@PathVariable long orgId) {
		return holidayService.saveHoliday(holidayName, holidayDate,orgId);
	}
	
	 @GetMapping("/all/{orgId}")
	    public List<HolidayCalenderDto> getHolidays(@PathVariable long orgId) {
		 OrganisationEntity org =orgRepo.findById(orgId).orElse(null);
		 List<HolidayCalender> holidays = holidayRepo.findAllByOrganisation(org);
		 return convertToDto(holidays);
	    }


	 private List<HolidayCalenderDto> convertToDto(List<HolidayCalender> holidays) {
		    return holidays.stream()
		                   .map(holiday -> {
		                       HolidayCalenderDto dto = new HolidayCalenderDto();
		                       dto.setHolidayId(holiday.getHolidayId());
		                       dto.setHolidayName(holiday.getHolidayName());
		                       dto.setHolidayDate(holiday.getHolidayDate());
		                       return dto;
		                   })
		                   .collect(Collectors.toList());
		}

	 @DeleteMapping("/{holidayId}")
	 public void deleteHoliday(@PathVariable long holidayId) {
		 holidayService.deleteHoliday(holidayId);
	 }

}
