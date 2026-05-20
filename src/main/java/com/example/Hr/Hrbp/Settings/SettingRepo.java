package com.example.Hr.Hrbp.Settings;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.Hr.Hrbp.Organisation.OrganisationEntity;

@Repository
public interface SettingRepo extends JpaRepository<SettingEntity, Long>{

	List<SettingEntity> findAllByOrganisation(OrganisationEntity org);

	SettingEntity findByOrganisationAndShiftType(OrganisationEntity org, String shiftType);

	SettingEntity findByStartTimeAndOrganisation(String shift, OrganisationEntity organisation);

//	List<SettingEntity> findByStartTime(String shift);

	

//	SettingEntity findByStartTime(String shift);

}
