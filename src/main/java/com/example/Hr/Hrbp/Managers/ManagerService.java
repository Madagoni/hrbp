package com.example.Hr.Hrbp.Managers;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.Hr.Hrbp.EmployeeRegistration.DuplicateRecordException;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeDTO;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntity;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeUtil;
import com.example.Hr.Hrbp.Organisation.OrganisationEntity;
import com.example.Hr.Hrbp.Organisation.OrganisationRepository;
import com.example.Hr.Hrbp.Settings.SettingEntity;
import com.example.Hr.Hrbp.emailOTPverification.EmailService;

import jakarta.mail.MessagingException;
import jakarta.persistence.EntityNotFoundException;

@Service
public class ManagerService {

	@Autowired
	private ManagerRepo managerRepo;
	@Autowired
	private EmployeeUtil employeeUtil;

	@Autowired
	private EmailService emailservice;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private OrganisationRepository organisationRepository;

	///////////////////////////// save Manager
	///////////////////////////// /////////////////////////////////////////////

	public Managers saveManager(Managers employeeReg) throws MessagingException {

		if (managerRepo.existsByEmailId(employeeReg.getEmailId())) {
			throw new DuplicateRecordException("Email ID already exists");
		}
		if (managerRepo.existsByContactNumber1(employeeReg.getContactNumber1())) {
			throw new DuplicateRecordException("ContactNumber1 ID already exists");
		}

		// Generate random password
		String generatedPassword = employeeUtil.generateRandomPassword();
		String encodedPassword = passwordEncoder.encode(generatedPassword);

		// Extract the first 3 characters of the company name for the Employee ID prefix
		OrganisationEntity organisation = employeeReg.getOrganisation();
		String companyName = organisation.getCompanyName();
		// companyName.length() >= 3 ? companyName.substring(0, 3).toUpperCase() :
		// "ABC"; // Default prefix if companyName is too short
		String companyPrefix = "MNR";
		// Get the highest employee ID for the company prefix and generate the next one
		Integer maxEmployeeId = managerRepo.findMaxEmployeeIdByPrefix(companyPrefix);
		int nextEmployeeNumber = (maxEmployeeId != null) ? maxEmployeeId + 1 : 1; // Start from 1 if no IDs exist yet

		// Generate Employee ID using the company prefix and next employee number
		String generatedEmployeeId = String.format("%s-%03d", companyPrefix, nextEmployeeNumber);

		employeeReg.setEmployeeId(generatedEmployeeId);
		employeeReg.setPassword(encodedPassword);

		String firstName = employeeReg.getFirstName();
		String companyEmailId = organisation.getCompanyEmailId();

		String emailTo = employeeReg.getEmailId();
		String subject = "Your Registration with " + companyName + " is Successful – Next Steps Inside";

		// Send email with company and organization name included
		emailservice.sendEmail(emailTo, firstName, subject, generatedPassword, generatedEmployeeId, companyName,
				subject, companyEmailId);

		System.out.println("generatedPassword : " + generatedPassword);
		// StoreDepartment the password in employeeUtil
		employeeUtil.storePassword(employeeReg.getEmployeeId(), generatedPassword);

		// Save employee details in the repository
		return managerRepo.save(employeeReg);
	}

	public List<ManagersDto> getAllManagers(long orgId) {

		OrganisationEntity org = organisationRepository.findById(orgId).orElse(null);

		List<Managers> managers = managerRepo.findAllByOrganisation(org);

		return convertToDtoList(managers);
	}

	public List<ManagersNameDto> getAllManagersNamesOnly(long orgId) {

		OrganisationEntity org = organisationRepository.findById(orgId).orElse(null);

		List<Managers> managers = managerRepo.findAllByOrganisation(org);

		return convertToDtoListNamesOnly(managers);
	}

	public ManagersDto convertToDto(Managers manager) {
		ManagersDto dto = new ManagersDto();
		dto.setmId(manager.getmId());
		dto.setPrefix(manager.getPrefix());
		dto.setFirstName(manager.getFirstName());
		dto.setLastName(manager.getLastName());
		dto.setEmployeeId(manager.getEmployeeId());
		dto.setEmailId(manager.getEmailId());
		dto.setContactNumber1(manager.getContactNumber1());
		dto.setGender(manager.getGender());
		dto.setDateofBirth(manager.getDateofBirth());
		dto.setBloodGroup(manager.getBloodGroup());
		dto.setNationality(manager.getNationality());
		dto.setJoiningDate(manager.getJoiningDate());
		dto.setHno(manager.getHno());
		dto.setCity(manager.getCity());
		dto.setState(manager.getState());
		dto.setVerified(manager.isVerified());
		dto.setHigherQualification(manager.getHigherQualification());
		dto.setWorkStatus(manager.getWorkStatus());
		dto.setMaritalStatus(manager.getMaritalStatus());
		dto.setContactNumber2(manager.getContactNumber2());
		dto.setFatherName(manager.getFatherName());
		dto.setMotherName(manager.getMotherName());
		//dto.setProfilePic(manager.getProfilePic());

		OrganisationEntity organisation = manager.getOrganisation();
		if (organisation != null && organisation.getSettingEntity() != null) {
			for (SettingEntity setting : organisation.getSettingEntity()) {
				if (setting.getStartTime().equals(manager.getShift())) {
					dto.setShiftType(setting.getShiftType());
					dto.setShift(manager.getShift());

					break;
				}
			}
		}

		return dto;
	}

	public ManagersNameDto convertToDtoNamesOnly(Managers manager) {
		ManagersNameDto dto = new ManagersNameDto();
		dto.setmId(manager.getmId());
		dto.setFirstName(manager.getFirstName() + " " + manager.getLastName());
		dto.setEmployeeId(manager.getEmployeeId());
		return dto;
	}

	public List<ManagersNameDto> convertToDtoListNamesOnly(List<Managers> managersList) {
		return managersList.stream().map(this::convertToDtoNamesOnly).collect(Collectors.toList());
	}

	public List<ManagersDto> convertToDtoList(List<Managers> managersList) {
		return managersList.stream().map(this::convertToDto).collect(Collectors.toList());
	}

	public ManagersDto partiallyUpdateManager(String employeeId, ManagersDto dto) {

		Managers manager = managerRepo.findByEmployeeId(employeeId)
				.orElseThrow(() -> new IllegalArgumentException("Manager not found with id: " + employeeId));

		Optional.ofNullable(dto.getPrefix()).ifPresent(manager::setPrefix);
		Optional.ofNullable(dto.getFirstName()).ifPresent(manager::setFirstName);
		Optional.ofNullable(dto.getLastName()).ifPresent(manager::setLastName);
		Optional.ofNullable(dto.getEmployeeId()).ifPresent(manager::setEmployeeId);
		Optional.ofNullable(dto.getPassword()).ifPresent(manager::setPassword);
		Optional.ofNullable(dto.getEmailId()).ifPresent(manager::setEmailId);
		Optional.ofNullable(dto.getContactNumber1()).ifPresent(manager::setContactNumber1);
		Optional.ofNullable(dto.getGender()).ifPresent(manager::setGender);
		Optional.ofNullable(dto.getDateofBirth()).ifPresent(manager::setDateofBirth);
		Optional.ofNullable(dto.getBloodGroup()).ifPresent(manager::setBloodGroup);
		Optional.ofNullable(dto.getNationality()).ifPresent(manager::setNationality);
		Optional.ofNullable(dto.getJoiningDate()).ifPresent(manager::setJoiningDate);
		Optional.ofNullable(dto.getHno()).ifPresent(manager::setHno);
		Optional.ofNullable(dto.getCity()).ifPresent(manager::setCity);
		Optional.ofNullable(dto.getState()).ifPresent(manager::setState);
		Optional.ofNullable(dto.getMaritalStatus()).ifPresent(manager::setMaritalStatus);
		Optional.ofNullable(dto.getContactNumber2()).ifPresent(manager::setContactNumber2);
		Optional.ofNullable(dto.getFatherName()).ifPresent(manager::setFatherName);
		Optional.ofNullable(dto.getMotherName()).ifPresent(manager::setMotherName);
		Optional.ofNullable(dto.isVerified()).ifPresent(manager::setVerified);
		Optional.ofNullable(dto.getWorkStatus()).ifPresent(manager::setWorkStatus);
		Optional.ofNullable(dto.getShift()).ifPresent(manager::setShift);


		Managers updatedManager = managerRepo.save(manager);
		return convertToDto(updatedManager);
	}

	private byte[] compressImage(MultipartFile imageFile) throws IOException {
		BufferedImage image = ImageIO.read(imageFile.getInputStream());
		ByteArrayOutputStream compressedImageStream = new ByteArrayOutputStream();

		ImageWriter jpgWriter = ImageIO.getImageWritersByFormatName("jpg").next();
		ImageWriteParam jpgWriteParam = jpgWriter.getDefaultWriteParam();
		jpgWriteParam.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
		jpgWriteParam.setCompressionQuality(0.75f); // Change the quality level to desired value

		try (ImageOutputStream outputStream = ImageIO.createImageOutputStream(compressedImageStream)) {
			jpgWriter.setOutput(outputStream);
			jpgWriter.write(null, new javax.imageio.IIOImage(image, null, null), jpgWriteParam);
		}
		jpgWriter.dispose();

		return compressedImageStream.toByteArray();
	}

	public ManagersDto getByManagerId(String employeeId) {
		Managers manager = managerRepo.findByEmployeeId(employeeId)
				.orElseThrow(() -> new EntityNotFoundException("Manager not found with ID: " + employeeId));

		return convertToDto(manager);
	}

//	public ManagersDto updateManager(String employeeId, MultipartFile profilePic) throws IOException {
//		EmployeeRegEntity emp = employeeRepo.findByEmployeeId(employeeId).orElse(null);
//		Managers manager = managerRepo.findByEmployeeId(employeeId).orElse(null);		
//				
//		
//		if (emp == null && manager == null) {
//		    throw new RuntimeException("Employee or Manager with given employeeId not found");
//		}		
//		
//		
//		if (!managers.isPresent()) {
//			throw new IllegalArgumentException("managers not found with id: " + mId);
//		}
//		Managers managers2 = managers.get();
//		managers2.setProfilePic(profilePic.getBytes());
//
//		Managers mang = managerRepo.save(managers2);
//		return convertToDto(mang);
//
//	}

}
