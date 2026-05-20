package com.example.Hr.Hrbp.Managers;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.Hr.Hrbp.Authentication.auth.AuthenticationResponse;
import com.example.Hr.Hrbp.Authentication.auth.AuthenticationService;
import com.example.Hr.Hrbp.Authentication.user.Role;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeDTO;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegUpdateDto;
import com.example.Hr.Hrbp.Organisation.OrganisationDto;
import com.example.Hr.Hrbp.Organisation.OrganisationEntity;
import com.example.Hr.Hrbp.Organisation.OrganisationRepository;


@RestController
@RequestMapping("api/managers")
public class ManagersController {

	@Autowired
	private ManagerRepo managersRepo;

	@Autowired
	private OrganisationRepository organisationRepo;

	@Autowired
	private ManagerService managerService;

	@Autowired
	private AuthenticationService authenticationService;

	@PostMapping("/save/{OrgId}")
	public AuthenticationResponse saveEmployeeById(@PathVariable long OrgId, @RequestParam String prefix,
			@RequestParam String firstName, @RequestParam String lastName, @RequestParam String emailId,
			@RequestParam String contactNumber1, @RequestParam(required = false) String gender,
			@RequestParam(required = false) String nationality, @RequestParam(required = false) String workEmail,
			@RequestParam(required = false) String maritalStatus,
			@RequestParam(required = false) String higherQualification,
			@RequestParam(required = false) String bloodGroup, @RequestParam String dateofBirth,
			@RequestParam String joiningDate,@RequestParam String previousCompanyName,
			@RequestParam String previousExperience,@RequestParam double currentCtc,
			@RequestParam String designation,@RequestParam String department,@RequestParam String panNumber,

			@RequestParam(required = false) String fatherName, @RequestParam(required = false) String motherName,
			@RequestParam(required = false) String hno, @RequestParam String city, @RequestParam String state,
			@RequestParam(required = false) String contactNumber2, @RequestParam Role role,
			@RequestParam String workStatus, @RequestParam(required = false) MultipartFile profilePic, @RequestParam String shift,
			@RequestParam String bankAccount,@RequestParam String bankName

	) throws IOException {

		try {
			// Create employee entity and set its properties
			Managers employeeSave = new Managers();
			OrganisationEntity organisationId = organisationRepo.findById(OrgId)
					.orElseThrow(() -> new IllegalArgumentException("Organisation not found with id: " + OrgId));

//			long employeeCount=employeeRepo.count();
//			System.out.println("count :"+employeeCount);
//			if (employeeCount >= 150) {
//				throw new IllegalStateException("Your package limit of 150 employees has been reached. Please upgrade your package.");
//			}
			// Set other properties
			employeeSave.setPrefix(prefix);
			employeeSave.setFirstName(firstName);
			employeeSave.setOrganisation(organisationId);
			employeeSave.setLastName(lastName);
			employeeSave.setEmailId(emailId);
			employeeSave.setContactNumber1(contactNumber1);
			employeeSave.setGender(gender);
			employeeSave.setDateofBirth(dateofBirth);
			employeeSave.setCity(city);
			employeeSave.setNationality(nationality);

		    employeeSave.setCurrentCtc(currentCtc);
			employeeSave.setHigherQualification(higherQualification);
			employeeSave.setJoiningDate(joiningDate);
//			 employeeSave.setAadharNumber(aadharNumber);
			 
			 employeeSave.setBankName(bankName);
			 employeeSave.setBankAccount(bankAccount);
//			 employeeSave.setIfscCode(ifscCode);
//			 employeeSave.setBankBranch(bankBranch);
			employeeSave.setState(state);
			employeeSave.setWorkStatus(workStatus);
			employeeSave.setShift(shift);

			// Optional fields
			if (maritalStatus != null)
				employeeSave.setMaritalStatus(maritalStatus);
			// if (passportNo != null) employeeSave.setPassportNo(passportNo);
			// if (uan != null) employeeSave.setUan(uan);
			if (bloodGroup != null)
				employeeSave.setBloodGroup(bloodGroup);
			 if (previousCompanyName != null)
			 employeeSave.setPreviousCompanyName(previousCompanyName);
			 if (previousExperience != null)
			 employeeSave.setPreviousExperience(previousExperience);
			// if (department != null) employeeSave.setDepartment(department);
			// if (designation != null) employeeSave.setDesignation(designation);
			if (fatherName != null)
				employeeSave.setFatherName(fatherName);
			if (motherName != null)
				employeeSave.setMotherName(motherName);
			if (hno != null)
				employeeSave.setHno(hno);
			if (contactNumber2 != null)
				employeeSave.setContactNumber2(contactNumber2);

			// Compress and set the profile picture
			if (profilePic != null && !profilePic.isEmpty()) {
			    byte[] compressedProfilePic = compressImage(profilePic);
			    employeeSave.setProfilePic(compressedProfilePic);
			}

			employeeSave.setPanNumber(panNumber);
			employeeSave.setDepartment(department);
			employeeSave.setDesignation(designation);
			// Compress and set the document
//	        if (!document1.isEmpty()) {
//	            byte[] compressedDocument = compressPDF(document1);
//	            employeeSave.setDocument1(compressedDocument);
//	        }

			employeeSave.setRole(role);

			// Save the employee
			Managers savedEmployee = managerService.saveManager(employeeSave);

			// Generate and return JWT response
			return authenticationService.generateJwtResponse(savedEmployee);

		} catch (Exception e) {
			// Return an error response
			return new AuthenticationResponse(null, null, e.getMessage());
		}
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

	// GET ALL MANAGERS
	@GetMapping("/getAllManagers/{orgId}")
	public ResponseEntity<List<ManagersDto>> getAllManagers(@PathVariable long orgId) {

		return new ResponseEntity<>(managerService.getAllManagers(orgId), HttpStatus.OK);
	}

	// GET ALL MANAGERS
	@GetMapping("/getAllManagersNamesOnly/{orgId}")
	public ResponseEntity<List<ManagersNameDto>> getAllManagersNamesOnly(@PathVariable long orgId) {

		return new ResponseEntity<>(managerService.getAllManagersNamesOnly(orgId), HttpStatus.OK);
	}

//	@PatchMapping("/update/{orgId}/{mId}")
//	public ResponseEntity<String> updateManager(@PathVariable Long orgId, @PathVariable Long mId,
//			@RequestParam(required = false) String firstName, @RequestParam(required = false) String lastName,
//			@RequestParam(required = false) String emailId, @RequestParam(required = false) String gender,
//			@RequestParam(required = false) String nationality, @RequestParam(required = false) String workEmail,
//			@RequestParam(required = false) String maritalStatus,
//			@RequestParam(required = false) String higherQualification,
//			@RequestParam(required = false) String bloodGroup, @RequestParam(required = false) String dateofBirth,
//			@RequestParam(required = false) String joiningDate,
//
//			@RequestParam(required = false) String fatherName, @RequestParam(required = false) String motherName,
//			@RequestParam(required = false) String hno, @RequestParam(required = false) String city,
//			@RequestParam(required = false) String state, @RequestParam(required = false) String contactNumber2,
//			@RequestParam(required = false) String workStatus, @RequestParam(required = false) MultipartFile profilePic,
//			@RequestParam(required = false) String shift
//
//	) throws IOException {
//
//		try {
//			managerService.updateManagerById(orgId, mId, firstName, lastName, emailId, gender, nationality, workEmail,
//					maritalStatus, higherQualification, bloodGroup, dateofBirth, joiningDate, fatherName, motherName,
//					hno, city, state, contactNumber2, workStatus, profilePic, shift);
//
//			return ResponseEntity.ok("Manager updated successfully.");
//		} catch (IllegalArgumentException e) {
//			return ResponseEntity.badRequest().body("Error: " + e.getMessage());
//		} catch (Exception e) {
//			return ResponseEntity.internalServerError().body("Unexpected Error: " + e.getMessage());
//		}
//	}
//	

	@PatchMapping("partial/updateManager/{employeeId}")
	public ResponseEntity<ManagersDto> partiallyUpdateManager(@PathVariable String employeeId,
			@RequestBody ManagersDto managersDto) {

		ManagersDto updatedManager = managerService.partiallyUpdateManager(employeeId, managersDto);
		return ResponseEntity.ok(updatedManager);
	}

	@GetMapping("getByManagerId/{employeeId}")
	public ResponseEntity<ManagersDto> getByManagerId(@PathVariable("employeeId") String employeeId) {
		ManagersDto dto = managerService.getByManagerId(employeeId);
		return ResponseEntity.ok(dto);
	}
	
	// For updateLocationAndRadius
			@PatchMapping("/updateLocationAndRadius/{orgId}")
			public ResponseEntity<String> updateLocationAndRadius(
					@PathVariable long orgId,
					@RequestParam double radius,
					@RequestParam double latitude,
					@RequestParam double longitude) {

//				if (radius < 100) {
//					return ResponseEntity.badRequest().body("Radius must be at least 100 meters.");
//				}

				Optional<OrganisationEntity> organisation = organisationRepo.findById(orgId);

				OrganisationEntity org = organisation.get();
				org.setRadius(radius);
				org.setLatitude(latitude);
				org.setLongitude(longitude);
				organisationRepo.save(org);

				return ResponseEntity.ok("Radius, Latitude, and Longitude updated successfully.");
			}
			
			
			/////////Radis ,Latitude and Longitude
			
			@GetMapping("/get/details/Latlong/{orgId}")
			public OrganisationDto getLatLong(@PathVariable long orgId) {
				
				Optional<OrganisationEntity> organisation = organisationRepo.findById(orgId);
				OrganisationEntity org = organisation.get();
				OrganisationDto dto = new OrganisationDto();
				dto.setLatitude(org.getLatitude());
				dto.setLongitude(org.getLongitude());
				dto.setRadius(org.getRadius());
	            return dto;
			}
			

	
	
	
/////////////////////////////////Documents Dto Update//////////////////////////////////////////
//	@PutMapping("updateManager/documents/{employeeId}")
//	public ManagersDto updateManager(@PathVariable String employeeId, @RequestParam MultipartFile profilePic)
//			throws IOException {
//		return managerService.updateManager(employeeId, profilePic);
//	}

}
