package com.example.Hr.Hrbp.Settings;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.Hr.Hrbp.Organisation.OrganisationEntity;

@Service
public class SettingService {
	
	@Autowired
	private SettingRepo settingRepo;

	public void uploadShiftTimings(OrganisationEntity org, String shiftType, String startTime, String endTime) {
		SettingEntity set = new SettingEntity();
		set.setOrganisation(org);
		set.setShiftType(shiftType);
		set.setEndTime(endTime);
		set.setStartTime(startTime);
		settingRepo.save(set);
	}
	
	public void updateShiftTimings(long sId, String shiftType, String startTime, String endTime) {
	    SettingEntity existingShift = settingRepo.findById(sId)
	            .orElseThrow(() -> new IllegalArgumentException("Shift not found with id: " + sId));

	    if (shiftType != null && !shiftType.isEmpty()) {
	        existingShift.setShiftType(shiftType);
	    }

	    if (startTime != null && !startTime.isEmpty()) {
	        existingShift.setStartTime(startTime);
	    }

	    if (endTime != null && !endTime.isEmpty()) {
	        existingShift.setEndTime(endTime);
	    }

	    settingRepo.save(existingShift);
	}



	public List<SettingDto> getShiftTimings(OrganisationEntity org) {
		List<SettingEntity> all = settingRepo.findAllByOrganisation(org);
		List<SettingDto> dtos =new ArrayList();
		for(SettingEntity set : all) {
			SettingDto dto = new SettingDto();
			dto.setsId(set.getsId());
			dto.setEndTime(set.getEndTime());
			dto.setShiftType(set.getShiftType());
			dto.setStartTime(set.getStartTime());
			dtos.add(dto);
		}
		return dtos;
	}

}
