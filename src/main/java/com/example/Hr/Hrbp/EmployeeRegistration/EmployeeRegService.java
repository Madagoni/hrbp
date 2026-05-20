package com.example.Hr.Hrbp.EmployeeRegistration;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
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

import com.example.Hr.Hrbp.Managers.ManagerRepo;
import com.example.Hr.Hrbp.Managers.Managers;
import com.example.Hr.Hrbp.Organisation.OrganisationEntity;
import com.example.Hr.Hrbp.Organisation.OrganisationRepository;
import com.example.Hr.Hrbp.Settings.SettingEntity;
import com.example.Hr.Hrbp.Settings.SettingRepo;
import com.example.Hr.Hrbp.emailOTPverification.EmailService;

import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;

@Service
public class EmployeeRegService {

	@Autowired
	private EmployeeRegRepository employeeRepo;

	@Autowired
	private EmployeeUtil employeeUtil;

	@Autowired
	private EmailService emailservice;

	@Autowired
	private OrganisationRepository orgRepo;
	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private ManagerRepo managerRepo;
	
	@Autowired
	private SettingRepo settingRepo;

	//////////////////////// Verify User ///////////////////////////////

	public EmployeeRegEntity entireRecord(String emailId) {
		return employeeRepo.findByEmailId(emailId).orElse(null);
	}

	public List<EmployeeRegEntity> entireName(String firstName) {
		return employeeRepo.findByFirstName(firstName);
	}
	///////////////////////////// Employee
	///////////////////////////// /////////////////////////////////////////////

	public EmployeeRegEntity saveEmployee(EmployeeRegEntity employeeReg) throws MessagingException {

		if (employeeRepo.existsByEmailId(employeeReg.getEmailId())) {
			throw new DuplicateRecordException("Email ID already exists");
		}
		if (employeeRepo.existsByContactNumber1(employeeReg.getContactNumber1())) {
			throw new DuplicateRecordException("ContactNumber1 ID already exists");
		}

		// Generate random password
		String generatedPassword = employeeUtil.generateRandomPassword();
		String encodedPassword = passwordEncoder.encode(generatedPassword);

		// Extract the first 3 characters of the company name for the Employee ID prefix
		OrganisationEntity organisation = employeeReg.getOrganisation();
		String companyName = organisation.getCompanyName();
		String companyPrefix = companyName.length() >= 3 ? companyName.substring(0, 3).toUpperCase() : "ABC"; // Default
																												// prefix
																												// if
																												// companyName
																												// is
																												// too
																												// short

		// Get the highest employee ID for the company prefix and generate the next one
		Integer maxEmployeeId = employeeRepo.findMaxEmployeeIdByPrefix(companyPrefix);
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
		return employeeRepo.save(employeeReg);
	}

	/////////////////////////// Change pAssword///////////////////

	// Changes the password of an employee after verifying the old password
	public boolean changePassword(String employeeId, String oldPassword, String newPassword) {
		// Verify the old password
		if (employeeUtil.verifyOldPassword(employeeId, oldPassword)) {

			System.out.println("comapre old and enter passwords");
			EmployeeRegEntity optionalEmployee = employeeRepo.findByEmployeeId(employeeId).orElse(null); // Assuming the
																											// repository
																											// method is
																											// findByEmployeeId(String
																											// employeeId)

			EmployeeRegEntity employee = optionalEmployee;
			employee.setPassword(passwordEncoder.encode(newPassword)); // Update the password in the entity
			employeeRepo.save(employee); // Save the updated entity
			return true; // Return success

		}
		return false; // Return failure if old password verification fails
	}

	public EmployeeDTO getByEmployeeId(String employeeId) {

		EmployeeRegEntity emp = employeeRepo.findByEmployeeId(employeeId).orElse(null);
		if (emp != null) {
			return convertdtoEmployeeProfile(emp);
		}

		Managers manager = managerRepo.findByEmployeeId(employeeId).orElse(null);
		if (manager != null) {
			return convertdtoManagerProfile(manager);
		}

		return null;
	}

	public EmployeeDTO getByEmployeeIdProfile(String employeeId, MultipartFile profilePic) throws IOException {

		EmployeeRegEntity emp = employeeRepo.findByEmployeeId(employeeId).orElse(null);
		if (emp != null) {
			if (profilePic != null && !profilePic.isEmpty()) {
				byte[] compressedProfilePic = compressImage(profilePic);
				emp.setProfilePic(compressedProfilePic);
				employeeRepo.save(emp);
			}
			return convertdtoEmployeeProfile(emp);
		}

		Managers manager = managerRepo.findByEmployeeId(employeeId).orElse(null);
		if (manager != null) {
			if (profilePic != null && !profilePic.isEmpty()) {
				byte[] compressedProfilePic = compressImage(profilePic);
				manager.setProfilePic(compressedProfilePic);
				managerRepo.save(manager);
			}

			return convertdtoManagerProfile(manager);
		}

		return null;
	}

	public EmployeeDTO getByEmployeeIdData(String employeeId) {

		EmployeeRegEntity emp = employeeRepo.findByEmployeeId(employeeId).orElse(null);
		if (emp != null) {

			return convertdto(emp);
		}

		Managers manager = managerRepo.findByEmployeeId(employeeId).orElse(null);
		if (manager != null) {

			return convertdto(manager);
		}

		return null;
	}

	public EmployeeDTO convertdtoEmployeeProfile(EmployeeRegEntity employee) {
		EmployeeDTO dto = new EmployeeDTO();

		dto.setEmployeeId(employee.getEmployeeId());
		dto.setFirstName(employee.getFirstName());
		dto.setLastName(employee.getLastName());
		dto.setWorkStatus(employee.getWorkStatus());

		return dto;
	}

	public EmployeeDTO convertdto(EmployeeRegEntity employee) {
		EmployeeDTO dto = new EmployeeDTO();
		dto.setEmpId(employee.getEmpId());
		dto.setPrefix(employee.getPrefix());
		dto.setFirstName(employee.getFirstName());
		dto.setLastName(employee.getLastName());
		dto.setEmployeeId(employee.getEmployeeId());
		dto.setPassword(employee.getPassword());
		dto.setEmailId(employee.getEmailId());
		dto.setContactNumber1(employee.getContactNumber1());
		dto.setGender(employee.getGender());
		dto.setDateofBirth(employee.getDateofBirth());
		dto.setBloodGroup(employee.getBloodGroup());
		dto.setNationality(employee.getNationality());
		dto.setWorkEmail(employee.getWorkEmail());
		dto.setJoiningDate(employee.getJoiningDate());
		dto.setHno(employee.getHno());
		dto.setCity(employee.getCity());
		dto.setState(employee.getState());

		dto.setMaritalStatus(employee.getMaritalStatus());
		dto.setContactNumber2(employee.getContactNumber2());
        
		// Family details
		dto.setFatherName(employee.getFatherName());
		dto.setMotherName(employee.getMotherName());
		dto.setProfilePic(employee.getProfilePic());
		dto.setPanNumber(employee.getPanNumber());
		dto.setDepartment(employee.getDepartment());
		dto.setDesignation(employee.getDesignation());
		dto.setBankAccount(employee.getBankAccount());
		dto.setBankName(employee.getBankName());
		
		
		dto.setCurrentCtc(employee.getCurrentCtc());
		System.out.println("Value : "+employee.getCurrentCtc());
		dto.setPreviousCompanyName(employee.getPreviousCompanyName());
		dto.setPreviousExperience(employee.getPreviousExperience());

		// Education qualification
		dto.setHigherQualification(employee.getHigherQualification());
		dto.setWorkStatus(employee.getWorkStatus());
		dto.setShift(employee.getShift());
		SettingEntity s=settingRepo.findByStartTimeAndOrganisation(employee.getShift(),employee.getOrganisation());
		if(s != null) {
		dto.setShiftType(s.getShiftType());
		}
		return dto;
	}

	public EmployeeDTO convertdtoManagerProfile(Managers manager) {
		EmployeeDTO dto = new EmployeeDTO();
		dto.setEmployeeId(manager.getEmployeeId());
		dto.setFirstName(manager.getFirstName());
		dto.setLastName(manager.getLastName());
		dto.setWorkStatus(manager.getWorkStatus());
		

		return dto;
	}

	public EmployeeDTO convertdto(Managers manager) {
		EmployeeDTO dto = new EmployeeDTO();
		dto.setEmpId(manager.getmId());
		dto.setPrefix(manager.getPrefix());
		dto.setFirstName(manager.getFirstName());
		dto.setLastName(manager.getLastName());
		dto.setEmployeeId(manager.getEmployeeId());
		dto.setPassword(manager.getPassword());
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

		dto.setMaritalStatus(manager.getMaritalStatus());
		dto.setContactNumber2(manager.getContactNumber2());
		
		dto.setPanNumber(manager.getPanNumber());
		dto.setDepartment(manager.getDepartment());
		dto.setDesignation(manager.getDesignation());

		// Family details
		dto.setFatherName(manager.getFatherName());
		dto.setMotherName(manager.getMotherName());
		dto.setProfilePic(manager.getProfilePic());
		dto.setPanNumber(manager.getPanNumber());
		dto.setDepartment(manager.getDepartment());
		dto.setDesignation(manager.getDesignation());
		

		dto.setCurrentCtc(manager.getCurrentCtc());
		System.out.println("value : "+ manager.getCurrentCtc());
		dto.setPreviousCompanyName(manager.getPreviousCompanyName());
		dto.setPreviousExperience(manager.getPreviousExperience());
		
		dto.setBankAccount(manager.getBankAccount());
		dto.setBankName(manager.getBankName());
		

		// Education qualification
		dto.setHigherQualification(manager.getHigherQualification());
		dto.setWorkStatus(manager.getWorkStatus());
		dto.setShift(manager.getShift());
		SettingEntity s=settingRepo.findByStartTimeAndOrganisation(manager.getShift(),manager.getOrganisation());
		if(s != null) {
		dto.setShiftType(s.getShiftType());
		}

		return dto;
	}

	public List<EmployeeDTO> getAllEmployees() {
		List<EmployeeRegEntity> employees = employeeRepo.findAll();
		return employees.stream().map(this::convertToDTO).collect(Collectors.toList());
	}

	public List<EmployeeDTO> getAllByManager(long orgId, Managers manager) {
		OrganisationEntity organisation = orgRepo.findById(orgId).orElse(null);
		List<EmployeeRegEntity> employees = employeeRepo.findAllByManagerAndOrganisation(manager, organisation);
		return employees.stream().map(this::convertToDTO).collect(Collectors.toList());
	}

	public List<EmployeeDTO> getAllEmployeesOrgId(long orgId) {
		OrganisationEntity organisation = orgRepo.findById(orgId).orElse(null);
		if (organisation == null)
			return Collections.emptyList();

		List<EmployeeRegEntity> employees = employeeRepo.findAllByOrganisation(organisation);

		List<Managers> managers = managerRepo.findAllByOrganisation(organisation);


		List<EmployeeDTO> allDtos = new ArrayList<>();

		for (EmployeeRegEntity emp : employees) {
			allDtos.add(convertToDTO(emp));
		}

		for (Managers manager : managers) {
			allDtos.add(convertToDTOManager(manager));
		}

		return allDtos;
	}

	// Convert Entity to DTO
	private EmployeeDTO convertToDTO(EmployeeRegEntity employee) {
		EmployeeDTO dto = new EmployeeDTO();
		dto.setEmpId(employee.getEmpId());
		dto.setPrefix(employee.getPrefix());
		dto.setFirstName(employee.getFirstName());
		dto.setLastName(employee.getLastName());
		dto.setEmployeeId(employee.getEmployeeId());
		// dto.setPassword(employee.getPassword());
		dto.setEmailId(employee.getEmailId());
		dto.setContactNumber1(employee.getContactNumber1());
		dto.setGender(employee.getGender());
		dto.setDateofBirth(employee.getDateofBirth());
		dto.setBloodGroup(employee.getBloodGroup());
		dto.setNationality(employee.getNationality());
		dto.setWorkEmail(employee.getWorkEmail());
		dto.setJoiningDate(employee.getJoiningDate());
		dto.setHno(employee.getHno());
		dto.setCity(employee.getCity());
		dto.setState(employee.getState());

		// Personal details

		dto.setMaritalStatus(employee.getMaritalStatus());
		dto.setContactNumber2(employee.getContactNumber2());

		// Family details
		dto.setFatherName(employee.getFatherName());
		dto.setMotherName(employee.getMotherName());

		// Education qualification
		dto.setHigherQualification(employee.getHigherQualification());

		// Other fields
		dto.setVerified(employee.isVerified());
		
		dto.setShift(employee.getShift());
		

		SettingEntity s=settingRepo.findByStartTimeAndOrganisation(employee.getShift(),employee.getOrganisation());
		if(s != null) {
			dto.setShiftType(s.getShiftType());
		}

		
		dto.setWorkStatus(employee.getWorkStatus());

		return dto;
	}

	private EmployeeDTO convertToDTOManager(Managers manager) {
		EmployeeDTO dto = new EmployeeDTO();
		dto.setEmpId(manager.getmId());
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
		dto.setMaritalStatus(manager.getMaritalStatus());
		dto.setContactNumber2(manager.getContactNumber2());
		dto.setFatherName(manager.getFatherName());
		dto.setMotherName(manager.getMotherName());
		dto.setHigherQualification(manager.getHigherQualification());
		dto.setVerified(manager.isVerified());
		dto.setRole(manager.getRole());
		dto.setWorkStatus(manager.getWorkStatus());
		dto.setProfilePic(manager.getProfilePic());
		dto.setShift(manager.getShift());

		return dto;
	}

	public void clearAllCache() {
		System.out.println("**** all cache evicted");

	}

	@Transactional

	public EmployeeDTO updateByEmployeeId(Long empId, String prefix, String firstName, String lastName,
			String employeeId, String password, String emailId, String contactNumber1, String gender, String bloodGroup,
			String dateofBirth, String nationality, String workEmail, String joiningDate, String hno, String city,
			String state, String aadharNumber, String panNumber, String passportNo, String maritalStatus,
			String contactNumber2, String uan, String fatherName, String motherName, String previousCompanyName,
			String previousExperience, String department, String designation, double currentCtc,
			String higherQualification, String bankName, String bankAccount, String ifscCode, String bankBranch,
			MultipartFile profilePic) throws IOException {

		EmployeeRegEntity existingEmployee = employeeRepo.findById(empId)
				.orElseThrow(() -> new RuntimeException("Employee not found with id: " + empId));
		existingEmployee.setPrefix(prefix);
		existingEmployee.setFirstName(firstName);
		existingEmployee.setLastName(lastName);
		existingEmployee.setEmailId(emailId);
		existingEmployee.setContactNumber1(contactNumber1);
		existingEmployee.setGender(gender);
		existingEmployee.setDateofBirth(dateofBirth);
		existingEmployee.setBloodGroup(bloodGroup);
		existingEmployee.setNationality(nationality);
		existingEmployee.setWorkEmail(workEmail);
		existingEmployee.setMaritalStatus(maritalStatus);

		existingEmployee.setHigherQualification(higherQualification);
		existingEmployee.setJoiningDate(joiningDate);

		existingEmployee.setFatherName(fatherName);
		existingEmployee.setMotherName(motherName);
		existingEmployee.setHno(hno);
		existingEmployee.setCity(city);
		existingEmployee.setState(state);
		existingEmployee.setContactNumber2(contactNumber2);
		existingEmployee.setProfilePic(profilePic.getBytes());
//        existingEmployee.setDocument1(document1.getBytes());

		EmployeeRegEntity emp = employeeRepo.save(existingEmployee);
		return convertToDTO(emp);
	}

	///////////////// update basic details//////////////
	public EmployeeDTO updateBasicDetails(long empId, BasicDto basicDto) {
		Optional<EmployeeRegEntity> optionalEmployee = employeeRepo.findById(empId);
		if (!optionalEmployee.isPresent()) {
			throw new IllegalArgumentException("Employee not found with id: " + empId);
		}
		EmployeeRegEntity existingEmployee = optionalEmployee.get();
		existingEmployee.setContactNumber1(basicDto.getContactNumber1());
		existingEmployee.setCity(basicDto.getCity());
		existingEmployee.setHno(basicDto.getHno());
		existingEmployee.setState(basicDto.getState());

		EmployeeRegEntity emp = employeeRepo.save(existingEmployee);
		return convertToDTO(emp);

	}

	///////////////// update Document details//////////////
	public EmployeeDTO updateDocumentDetails(String employeeId, MultipartFile profilePic) throws IOException {
	    EmployeeRegEntity emp = employeeRepo.findByEmployeeId(employeeId).orElse(null);
	    Managers manager = managerRepo.findByEmployeeId(employeeId).orElse(null);

	    if (emp == null && manager == null) {
	        throw new RuntimeException("Employee or Manager with given employeeId not found");
	    }

	    if (manager != null) {
	        if (profilePic != null && !profilePic.isEmpty()) {
	            byte[] compressedProfilePic = compressImage(profilePic);
	            manager.setProfilePic(compressedProfilePic);
	            managerRepo.save(manager);
	        }

	        // 🛑 Return manager DTO or a response if emp is null
	        if (emp == null) {
	            return convertToDTOManager(manager); // <-- You need to create this method if not already
	        }
	    }

	    if (emp != null) {
	        if (profilePic != null && !profilePic.isEmpty()) {
	            byte[] compressedProfilePic = compressImage(profilePic);
	            emp.setProfilePic(compressedProfilePic);
	        }
	        emp = employeeRepo.save(emp);
	        return convertToDTO(emp);
	    }

	    // Safety fallback (shouldn't reach here)
	    throw new RuntimeException("Unexpected error occurred during document update");
	}


	// Method to compress an image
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

	////////////////////// Update Family Dto//////////////////////

	public EmployeeDTO updatefamilyDetails(long empId, FamilyDto familyDto) {
		Optional<EmployeeRegEntity> optionalEmployee = employeeRepo.findById(empId);
		if (!optionalEmployee.isPresent()) {
			throw new IllegalArgumentException("Employee not found with id: " + empId);
		}
		EmployeeRegEntity existingEmployee = optionalEmployee.get();
		existingEmployee.setFatherName(familyDto.getFatherName());
		existingEmployee.setMotherName(familyDto.getMotherName());
		EmployeeRegEntity emp = employeeRepo.save(existingEmployee);
		return convertToDTO(emp);

	}

	////////////////////// Update HighestQualification Dto//////////////////////

	public EmployeeDTO updatehigherDetails(long empId, HighestQualificationDto higherQualificationDto) {
		Optional<EmployeeRegEntity> optionalEmployee = employeeRepo.findById(empId);
		if (!optionalEmployee.isPresent()) {
			throw new IllegalArgumentException("Employee not found with id: " + empId);
		}
		EmployeeRegEntity existingEmployee = optionalEmployee.get();
		existingEmployee.setHigherQualification(higherQualificationDto.getHigherQualification());
		EmployeeRegEntity emp = employeeRepo.save(existingEmployee);
		return convertToDTO(emp);

	}

	////////////////////// Update SalaryBreakDown Dto//////////////////////

	public EmployeeRegEntity updateSalaryDetails(long empId, SalaryBreakdown salaryDto) {
		Optional<EmployeeRegEntity> optionalEmployee = employeeRepo.findById(empId);
		if (!optionalEmployee.isPresent()) {
			throw new IllegalArgumentException("Employee not found with id: " + empId);
		}
		EmployeeRegEntity existingEmployee = optionalEmployee.get();

		return employeeRepo.save(existingEmployee);

	}

	////////////////////// Update Personal Dto//////////////////////

	public EmployeeDTO updatepersonalDetails(long empId, PersonalDto personalDto) {
		Optional<EmployeeRegEntity> optionalEmployee = employeeRepo.findById(empId);
		if (!optionalEmployee.isPresent()) {
			throw new IllegalArgumentException("Employee not found with id: " + empId);
		}
		EmployeeRegEntity existingEmployee = optionalEmployee.get();

		existingEmployee.setContactNumber2(personalDto.getContactNumber2());

		existingEmployee.setMaritalStatus(personalDto.getMaritalStatus());

		EmployeeRegEntity emp = employeeRepo.save(existingEmployee);
		return convertToDTO(emp);

	}

	////////////////////// Update PreviousExp Dto//////////////////////

	public EmployeeDTO updatepreviousDetails(long empId, PreviousExperienceDto previousExperienceDto) {
		Optional<EmployeeRegEntity> optionalEmployee = employeeRepo.findById(empId);
		if (!optionalEmployee.isPresent()) {
			throw new IllegalArgumentException("Employee not found with id: " + empId);
		}
		EmployeeRegEntity existingEmployee = optionalEmployee.get();

		EmployeeRegEntity emp = employeeRepo.save(existingEmployee);
		return convertToDTO(emp);

	}

	//////////////////// update salary///////////////

	public EmployeeDTO salaryUpdateByEmployeeId(long empId, long bonus, long otherEarnings, long overTime,
			long incentive, long tax, long pf, long loanRepayment, long earlyLeavingFine, long lateComingFine,
			long otherDeductions) {
		Optional<EmployeeRegEntity> optionalEmployee = employeeRepo.findById(empId);
		if (!optionalEmployee.isPresent()) {
			throw new IllegalArgumentException("Employee not found with id: " + empId);
		}
		EmployeeRegEntity existingEmployee = optionalEmployee.get();

		// existingEmployee.setHra(hra);
		// existingEmployee.setDra(dra);
		// existingEmployee.setPetrolAllowance(petrolAllowance);
		EmployeeRegEntity emp = employeeRepo.save(existingEmployee);
		return convertToDTO(emp);

	}

	////////////////////// Update PreviousExp Dto//////////////////////

	public EmployeeDTO updateBankDetails(long empId, BankDto bankDto) {
		Optional<EmployeeRegEntity> optionalEmployee = employeeRepo.findById(empId);
		if (!optionalEmployee.isPresent()) {
			throw new IllegalArgumentException("Employee not found with id: " + empId);
		}
		EmployeeRegEntity existingEmployee = optionalEmployee.get();

		EmployeeRegEntity emp = employeeRepo.save(existingEmployee);
		return convertToDTO(emp);

	}

	public long getTotalEmployeeCountByOrganisation(long orgId) {
		long emp = employeeRepo.countByOrganisationId(orgId);

		long manager = managerRepo.countByOrganisationId(orgId);

		return emp + manager;
	}

	public long getTotalEmployeeCountByOrganisationBasedOnManager(long orgId, Managers managers) {
		long emp = employeeRepo.countByOrganisationIdAndManager(orgId, managers);
		//long manager = managerRepo.countByOrganisationId(orgId);
		return emp;
	}

	@Transactional // Ensures that the method runs within a transaction
	public void deleteEmployeeId(String employeeId) {
		employeeRepo.deleteByEmployeeId(employeeId);
		managerRepo.deleteByEmployeeId(employeeId);
	}

	//////////// Partially Update ///////////////////////////////////////////////

//	public EmployeeDTO updateEmployeePartially(Long empId, EmployeeRegUpdateDto dto) {
//		EmployeeRegEntity employee = employeeRepo.findById(empId).orElseThrow();
//
//		Optional.ofNullable(dto.getPrefix()).ifPresent(employee::setPrefix);
//		Optional.ofNullable(dto.getFirstName()).ifPresent(employee::setFirstName);
//		Optional.ofNullable(dto.getLastName()).ifPresent(employee::setLastName);
//		Optional.ofNullable(dto.getEmployeeId()).ifPresent(employee::setEmployeeId);
//		Optional.ofNullable(dto.getPassword()).ifPresent(employee::setPassword);
//		Optional.ofNullable(dto.getEmailId()).ifPresent(employee::setEmailId);
//		Optional.ofNullable(dto.getContactNumber1()).ifPresent(employee::setContactNumber1);
//		Optional.ofNullable(dto.getGender()).ifPresent(employee::setGender);
//		Optional.ofNullable(dto.getDateofBirth()).ifPresent(employee::setDateofBirth);
//		Optional.ofNullable(dto.getBloodGroup()).ifPresent(employee::setBloodGroup);
//		Optional.ofNullable(dto.getNationality()).ifPresent(employee::setNationality);
//		Optional.ofNullable(dto.getWorkEmail()).ifPresent(employee::setWorkEmail);
//		Optional.ofNullable(dto.getJoiningDate()).ifPresent(employee::setJoiningDate);
//		Optional.ofNullable(dto.getHno()).ifPresent(employee::setHno);
//		Optional.ofNullable(dto.getCity()).ifPresent(employee::setCity);
//		Optional.ofNullable(dto.getState()).ifPresent(employee::setState);
//		Optional.ofNullable(dto.getShift()).ifPresent(employee::setShift);
//
//		Optional.ofNullable(dto.getMaritalStatus()).ifPresent(employee::setMaritalStatus);
//		Optional.ofNullable(dto.getContactNumber2()).ifPresent(employee::setContactNumber2);
//
//		Optional.ofNullable(dto.getFatherName()).ifPresent(employee::setFatherName);
//		Optional.ofNullable(dto.getMotherName()).ifPresent(employee::setMotherName);
//		Optional.ofNullable(dto.isVerified()).ifPresent(employee::setVerified);
//		Optional.ofNullable(dto.getProfilePic()).ifPresent(employee::setProfilePic);
//		Optional.ofNullable(dto.getWorkStatus()).ifPresent(employee::setWorkStatus);
////        Optional.ofNullable(dto.getDocument1()).ifPresent(employee::setDocument1);
//		EmployeeRegEntity emp = employeeRepo.save(employee);
//		return convertToDTO(emp);
//	}

////////////Partially Update ///////////////////////////////////////////////
	@Transactional
	public EmployeeDTO updateEmployeePartially(String employeeId, EmployeeRegUpdateDto dto) {

		EmployeeRegEntity employee = employeeRepo.findByEmployeeId(employeeId).orElse(null);
		if (employee != null) {
			Optional.ofNullable(dto.getPrefix()).ifPresent(employee::setPrefix);
			Optional.ofNullable(dto.getFirstName()).ifPresent(employee::setFirstName);
			Optional.ofNullable(dto.getLastName()).ifPresent(employee::setLastName);
			Optional.ofNullable(dto.getEmployeeId()).ifPresent(employee::setEmployeeId);
			Optional.ofNullable(dto.getPassword()).ifPresent(employee::setPassword);
			Optional.ofNullable(dto.getEmailId()).ifPresent(employee::setEmailId);
			Optional.ofNullable(dto.getContactNumber1()).ifPresent(employee::setContactNumber1);
			Optional.ofNullable(dto.getGender()).ifPresent(employee::setGender);
			Optional.ofNullable(dto.getDateofBirth()).ifPresent(employee::setDateofBirth);
			Optional.ofNullable(dto.getBloodGroup()).ifPresent(employee::setBloodGroup);
			Optional.ofNullable(dto.getNationality()).ifPresent(employee::setNationality);
			Optional.ofNullable(dto.getWorkEmail()).ifPresent(employee::setWorkEmail);
			Optional.ofNullable(dto.getJoiningDate()).ifPresent(employee::setJoiningDate);
			Optional.ofNullable(dto.getHno()).ifPresent(employee::setHno);
			Optional.ofNullable(dto.getCity()).ifPresent(employee::setCity);
			Optional.ofNullable(dto.getState()).ifPresent(employee::setState);
			Optional.ofNullable(dto.getShift()).ifPresent(employee::setShift);
			Optional.ofNullable(dto.getBankAccount()).ifPresent(employee::setBankAccount);
			Optional.ofNullable(dto.getBankName()).ifPresent(employee::setBankName);

			Optional.ofNullable(dto.getMaritalStatus()).ifPresent(employee::setMaritalStatus);
			Optional.ofNullable(dto.getContactNumber2()).ifPresent(employee::setContactNumber2);

			Optional.ofNullable(dto.getFatherName()).ifPresent(employee::setFatherName);
			Optional.ofNullable(dto.getMotherName()).ifPresent(employee::setMotherName);
			Optional.ofNullable(dto.isVerified()).ifPresent(employee::setVerified);
			Optional.ofNullable(dto.getProfilePic()).ifPresent(employee::setProfilePic);
			Optional.ofNullable(dto.getWorkStatus()).ifPresent(employee::setWorkStatus);
			Optional.ofNullable(dto.getPreviousCompanyName()).ifPresent(employee::setPreviousCompanyName);
			Optional.ofNullable(dto.getPreviousExperience()).ifPresent(employee::setPreviousExperience);
			Optional.ofNullable(dto.getCurrentCtc()).ifPresent(employee::setCurrentCtc);
			Optional.ofNullable(dto.getPanNumber()).ifPresent(employee::setPanNumber);
			Optional.ofNullable(dto.getDepartment()).ifPresent(employee::setDepartment);
			Optional.ofNullable(dto.getDesignation()).ifPresent(employee::setDesignation);
			EmployeeRegEntity emp = employeeRepo.save(employee);

			return convertdto(emp);
		}

		Optional<Managers> managerOpt = managerRepo.findByEmployeeId(employeeId);

		if (managerOpt.isPresent()) {
			Managers manager = managerOpt.get();

			Optional.ofNullable(dto.getFirstName()).ifPresent(manager::setFirstName);
			Optional.ofNullable(dto.getLastName()).ifPresent(manager::setLastName);
			Optional.ofNullable(dto.getEmployeeId()).ifPresent(manager::setEmployeeId);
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
			Optional.ofNullable(dto.getShift()).ifPresent(manager::setShift);
			Optional.ofNullable(dto.getBankAccount()).ifPresent(manager::setBankAccount);
			Optional.ofNullable(dto.getBankName()).ifPresent(manager::setBankName);

			Optional.ofNullable(dto.getMaritalStatus()).ifPresent(manager::setMaritalStatus);
			Optional.ofNullable(dto.getContactNumber2()).ifPresent(manager::setContactNumber2);
			
			Optional.ofNullable(dto.getPreviousCompanyName()).ifPresent(manager::setPreviousCompanyName);
			Optional.ofNullable(dto.getPreviousExperience()).ifPresent(manager::setPreviousExperience);
			Optional.ofNullable(dto.getCurrentCtc()).ifPresent(manager::setCurrentCtc);
			Optional.ofNullable(dto.getPanNumber()).ifPresent(manager::setPanNumber);
			Optional.ofNullable(dto.getDepartment()).ifPresent(manager::setDepartment);
			Optional.ofNullable(dto.getDesignation()).ifPresent(manager::setDesignation);

			Optional.ofNullable(dto.getFatherName()).ifPresent(manager::setFatherName);
			Optional.ofNullable(dto.getMotherName()).ifPresent(manager::setMotherName);
			Optional.ofNullable(dto.isVerified()).ifPresent(manager::setVerified);
			Optional.ofNullable(dto.getProfilePic()).ifPresent(manager::setProfilePic);
			Optional.ofNullable(dto.getWorkStatus()).ifPresent(manager::setWorkStatus);
			Managers managers = managerRepo.save(manager);

			return convertToDTOManager(managers);
		}

		throw new RuntimeException("No employee or manager found with ID: " + employeeId);
	}

	public void partiallyUpdateEmployeeWorkStatus(String employeeId, String status) {

		boolean updated = false;

		// Check and update Employee
		Optional<EmployeeRegEntity> employeeOpt = employeeRepo.findByEmployeeId(employeeId);
		if (employeeOpt.isPresent()) {
			EmployeeRegEntity employee = employeeOpt.get();
			employee.setWorkStatus(status);
			employeeRepo.save(employee);
			updated = true;
		}

		// Check and update Manager
		Optional<Managers> managerOpt = managerRepo.findByEmployeeId(employeeId);
		if (managerOpt.isPresent()) {
			Managers manager = managerOpt.get();
			manager.setWorkStatus(status);
			managerRepo.save(manager);
			updated = true;
		}

		if (!updated) {
			throw new RuntimeException("No employee or manager found with ID: " + employeeId);
		}
	}

}