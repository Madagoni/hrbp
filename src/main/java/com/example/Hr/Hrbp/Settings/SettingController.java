package com.example.Hr.Hrbp.Settings;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.Hr.Hrbp.Organisation.OrganisationEntity;
import com.example.Hr.Hrbp.Organisation.OrganisationRepository;

@RestController
@RequestMapping(value = "/api/settings")
public class SettingController {
	
	
	@Autowired
	public OrganisationRepository organisationRepo;
	@Autowired
	public SettingService settingService;
	
	@PostMapping("/upload/shift/{orgId}")
	public void uploadShift(@PathVariable long orgId,@RequestParam String shiftType,@RequestParam String startTime,
			@RequestParam String endTime) {
		
		OrganisationEntity org = organisationRepo.findById(orgId)
				.orElseThrow(() -> new IllegalArgumentException("Organisation not found with id: " + orgId));
		

		settingService.uploadShiftTimings(org,shiftType,startTime,endTime);
	}
	
	@PatchMapping("/update/shift/{sId}")
	public ResponseEntity<String> updateShift(
	        @PathVariable long sId,
	        @RequestParam String shiftType,
	        @RequestParam(required = false) String startTime,
	        @RequestParam(required = false) String endTime) {

	   
	    settingService.updateShiftTimings(sId, shiftType, startTime, endTime);
	    return ResponseEntity.ok("Shift updated successfully");
	}

	
	@GetMapping("/getShifts/{orgId}")
	public List<SettingDto> getTimings(@PathVariable long orgId) {
		OrganisationEntity org = organisationRepo.findById(orgId)
				.orElseThrow(() -> new IllegalArgumentException("Organisation not found with id: " + orgId));
		
		return settingService.getShiftTimings(org);
	}
	
	

}
