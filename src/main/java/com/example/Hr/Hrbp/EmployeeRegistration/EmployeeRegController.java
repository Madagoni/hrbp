package com.example.Hr.Hrbp.EmployeeRegistration;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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
import com.example.Hr.Hrbp.Managers.ManagerRepo;
import com.example.Hr.Hrbp.Managers.Managers;
import com.example.Hr.Hrbp.Organisation.OrganisationEntity;
import com.example.Hr.Hrbp.Organisation.OrganisationRepository;
import com.example.Hr.Hrbp.Settings.SettingEntity;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.WriterProperties;

@RestController

@RequestMapping("api/employee")
public class EmployeeRegController {

	@Autowired
	public EmployeeRegService employeeService;

	@Autowired
	public OrganisationRepository organisationRepo;

	@Autowired
	private EmployeeRegRepository employeeRepo;
	@Autowired
	private ManagerRepo managerRepo;

	@Autowired
	private AuthenticationService authenticationService;

	////////////// get Record////////////

	@GetMapping("/email/{emailId}")
	public EmployeeRegEntity getRecord(@PathVariable String emailId) {
		return employeeService.entireRecord(emailId);
	}

	@GetMapping("/name/{firstName}")
	public List<EmployeeRegEntity> getName(@PathVariable String firstName) {
		return employeeService.entireName(firstName);
	}

	///////////////////// Register a employee////////////////////////////
	///////////////////////////////////////////////////////////////////

	@PostMapping("/save/{orgId}/{mId}")
	public AuthenticationResponse saveEmployeeById(@PathVariable long orgId, @PathVariable long mId,
			@RequestParam String prefix, @RequestParam String firstName, @RequestParam String lastName,
			@RequestParam String emailId, @RequestParam String contactNumber1,
			@RequestParam(required = false) String gender, @RequestParam(required = false) String nationality,
			@RequestParam(required = false) String workEmail, @RequestParam(required = false) String maritalStatus,
			@RequestParam(required = false) String higherQualification,
			@RequestParam(required = false) String bloodGroup, @RequestParam String dateofBirth,
			@RequestParam String joiningDate, @RequestParam(required = false) String fatherName,
			@RequestParam(required = false) String motherName, @RequestParam(required = false) String hno,
			@RequestParam String city, @RequestParam String state,
			@RequestParam(required = false) String contactNumber2, @RequestParam(required = false) String aadharNumber,
			@RequestParam Role role, @RequestParam String workStatus, @RequestParam(required = false) MultipartFile profilePic,
			@RequestParam String shift,@RequestParam(required = false) String previousCompanyName,
			@RequestParam(required = false) String previousExperience,@RequestParam double currentCtc,
			@RequestParam String panNumber,@RequestParam String department,@RequestParam String designation,
			@RequestParam String bankAccount,@RequestParam String bankName

	) throws IOException {

		try {
			// Create employee entity and set its properties
			EmployeeRegEntity employeeSave = new EmployeeRegEntity();
			OrganisationEntity organisationId = organisationRepo.findById(orgId)
					.orElseThrow(() -> new IllegalArgumentException("Organisation not found with id: " + orgId));

			Managers manager = managerRepo.findById(mId)
					.orElseThrow(() -> new IllegalArgumentException("Manager not found with id: " + mId));
			long employeeCount = employeeRepo.count();
			System.out.println("count :" + employeeCount);
			if (employeeCount >= 150) {
				throw new IllegalStateException(
						"Your package limit of 150 employees has been reached. Please upgrade your package.");
			}
			// Set other properties
			employeeSave.setPrefix(prefix);
			employeeSave.setFirstName(firstName);
			employeeSave.setOrganisation(organisationId);
			employeeSave.setManager(manager);
			employeeSave.setLastName(lastName);
			employeeSave.setEmailId(emailId);
			employeeSave.setContactNumber1(contactNumber1);
			employeeSave.setGender(gender);
			employeeSave.setDateofBirth(dateofBirth);
			employeeSave.setCity(city);
			employeeSave.setNationality(nationality);
			employeeSave.setWorkEmail(workEmail);

			employeeSave.setHigherQualification(higherQualification);
			employeeSave.setJoiningDate(joiningDate);

			employeeSave.setState(state);
			employeeSave.setWorkStatus(workStatus);
			employeeSave.setShift(shift);

			// Optional fields
			if (maritalStatus != null)
				employeeSave.setMaritalStatus(maritalStatus);

			if (bloodGroup != null)
				employeeSave.setBloodGroup(bloodGroup);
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
			if(previousCompanyName != null) {
				employeeSave.setPreviousCompanyName(previousCompanyName);
			}
			if(previousExperience != null) {
				employeeSave.setPreviousExperience(previousExperience);
			}
			if(currentCtc != 0) {
				employeeSave.setCurrentCtc(currentCtc);
			}
  
			employeeSave.setDepartment(department);
			employeeSave.setDesignation(designation);
			employeeSave.setPanNumber(panNumber);
			employeeSave.setBankAccount(bankAccount);
			employeeSave.setBankName(bankName);
			
			// Compress and set the document
//	        if (!document1.isEmpty()) {
//	            byte[] compressedDocument = compressPDF(document1);
//	            employeeSave.setDocument1(compressedDocument);
//	        }

			employeeSave.setRole(role);

			// Save the employee
			EmployeeRegEntity savedEmployee = employeeService.saveEmployee(employeeSave);

			// Generate and return JWT response
			return authenticationService.generateJwtResponse(savedEmployee);

		} catch (Exception e) {
			// Return an error response
			return new AuthenticationResponse(null, null, e.getMessage());
		}
	}

	/////////////////////////// Change Password///////////////////////////////////
	////////////////////////////////////////////////////////////////////////////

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

	// Method to compress a PDF document
	private byte[] compressPDF(MultipartFile pdfFile) throws IOException {
		ByteArrayOutputStream compressedPdfStream = new ByteArrayOutputStream();

		// Create a reader and writer for the PDF document
		PdfReader reader = new PdfReader(pdfFile.getInputStream());
		PdfWriter writer = new PdfWriter(compressedPdfStream, new WriterProperties().setCompressionLevel(9));

		// Create a new PDF document with the reader and writer
		PdfDocument pdfDocument = new PdfDocument(reader, writer);

		// Close the PDF document to finish the compression process
		pdfDocument.close();

		return compressedPdfStream.toByteArray();
	}

	// Method to compress any document
//	private byte[] compressDocument(MultipartFile documentFile) throws IOException {
//	    ByteArrayOutputStream compressedDocStream = new ByteArrayOutputStream();
//	    try (ZipOutputStream zipOut = new ZipOutputStream(compressedDocStream)) {
//	        ZipEntry zipEntry = new ZipEntry(documentFile.getOriginalFilename());
//	        zipOut.putNextEntry(zipEntry);
//	        zipOut.write(documentFile.getBytes());
//	        zipOut.closeEntry();
//	    }
//	    return compressedDocStream.toByteArray();
//	}
//	

	@GetMapping("getById/{employeeId}")
	public EmployeeDTO getByEmployeeId(@PathVariable("employeeId") String employeeId) {
		return employeeService.getByEmployeeId(employeeId);
	
	}
	
	@PatchMapping("getById/profileUpdate/{employeeId}")
	public EmployeeDTO getByEmployeeIdProfile(@PathVariable("employeeId") String employeeId,@RequestParam MultipartFile profile) throws IOException {
		return employeeService.getByEmployeeIdProfile(employeeId,profile);
	
	}
	
	@GetMapping("getById/profile/{employeeId}")
	public EmployeeDTO getByEmployeeIdData(@PathVariable("employeeId") String employeeId) throws IOException {
		return employeeService.getByEmployeeIdData(employeeId);
	
	}

	private EmployeeDTO convertToDTO(EmployeeRegEntity employee) {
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

		// Education qualification
		dto.setHigherQualification(employee.getHigherQualification());
		dto.setWorkStatus(employee.getWorkStatus());
		// Documents

//	        dto.setDocument1(employee.getDocument1());

		// Other fields
		dto.setVerified(employee.isVerified());
		OrganisationEntity organisation = employee.getOrganisation();
		if (organisation != null && organisation.getSettingEntity() != null) {
			for (SettingEntity setting : organisation.getSettingEntity()) {
				if (setting.getStartTime().equals(employee.getShift())) {
					dto.setShiftType(setting.getShiftType());
					dto.setShift(employee.getShift());

					break;
				}
			}
		}

		return dto;
	}

	@GetMapping("/getAll")
	public ResponseEntity<List<EmployeeDTO>> getAllEmployees() {
		List<EmployeeDTO> employees = employeeService.getAllEmployees();
		return ResponseEntity.ok(employees);
	}

	@GetMapping("/getAll/{orgId}/{mId}")
	public ResponseEntity<List<EmployeeDTO>> getAllEmployeesByManager(@PathVariable long orgId,
			@PathVariable long mId) {
		Managers manager = managerRepo.findById(mId).orElse(null);
		if (manager == null) {
			return ResponseEntity.notFound().build();
		}
		List<EmployeeDTO> employees = employeeService.getAllByManager(orgId, manager);
		return ResponseEntity.ok(employees);
	}

	@GetMapping("/getAll/{orgId}")
	public ResponseEntity<List<EmployeeDTO>> getAllEmployeesByOrgId(@PathVariable long orgId) {
		List<EmployeeDTO> employees = employeeService.getAllEmployeesOrgId(orgId);
		return ResponseEntity.ok(employees);
	}

	@PutMapping("update/{empId}")
	public ResponseEntity<EmployeeDTO> updateEmployeeById(@PathVariable("empId") long empId,
			@RequestParam String prefix, @RequestParam String firstName, @RequestParam String lastName,
			@RequestParam String emailId, @RequestParam String contactNumber1, @RequestParam String gender,
			@RequestParam String nationality, @RequestParam String bloodGroup, @RequestParam String workEmail,
			@RequestParam String maritalStatus, @RequestParam String passportNo, @RequestParam String relation,
			@RequestParam String higherQualification, @RequestParam String previousCompanyName,
			@RequestParam String dateofBirth, @RequestParam String joiningDate, @RequestParam String previousExperience,
			@RequestParam String department, @RequestParam String designation, @RequestParam double previousCtc,
			@RequestParam String fatherName, @RequestParam String motherName, @RequestParam String hno,
			@RequestParam String city, @RequestParam String state, @RequestParam String contactNumber2,
			@RequestParam String aadharNumber, @RequestParam String panNumber, @RequestParam String bankName,
			@RequestParam String bankAccount, @RequestParam String ifscCode, @RequestParam String bankBranch,
			@RequestParam MultipartFile profilePic, @RequestParam MultipartFile document1) throws IOException {

		try {
			// Create employee entity and set its properties

			EmployeeDTO updatedEmployee = employeeService.updateByEmployeeId(empId, prefix, firstName, lastName,
					firstName, lastName, emailId, contactNumber1, gender, bloodGroup, dateofBirth, nationality,
					workEmail, joiningDate, hno, city, state, aadharNumber, panNumber, passportNo, maritalStatus,
					contactNumber2, relation, fatherName, motherName, previousCompanyName, previousExperience,
					department, designation, previousCtc, higherQualification, bankName, bankAccount, ifscCode,
					bankBranch, profilePic);

			return ResponseEntity.ok(updatedEmployee);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
		}
	}

	@PutMapping("/salary/update/{empId}")
	public ResponseEntity<EmployeeDTO> salaryUpdateEmployeeById(@PathVariable("empId") long empId,
			@RequestParam long bonus, @RequestParam long otherEarnings, @RequestParam long overTime,
			@RequestParam long incentive, @RequestParam long tax, @RequestParam long pf,
			@RequestParam long loanRepayment, @RequestParam long earlyLeavingFine, @RequestParam long lateComingFine,
			@RequestParam long otherDeductions) throws IOException {

		try {
			// Create employee entity and set its properties

			EmployeeDTO updatedEmployee = employeeService.salaryUpdateByEmployeeId(empId, bonus, otherEarnings,
					overTime, incentive, tax, pf, loanRepayment, earlyLeavingFine, lateComingFine, otherDeductions);

			return ResponseEntity.ok(updatedEmployee);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
		}
	}

	/////////////////////////////////////////////////////////////////////////////////////
	/////////////////////////////// Basic Dto
	///////////////////////////////////////////////////////////////////////////////////// Update//////////////////////////////////////////
	@PutMapping("/update/basic/{empId}")
	public EmployeeDTO updateBasic(@PathVariable long empId, @RequestBody BasicDto basicDto) {
		return employeeService.updateBasicDetails(empId, basicDto);
	}

	/////////////////////////////// Documents Dto
	/////////////////////////////// Update//////////////////////////////////////////
	@PutMapping("/update/documents/{employeeId}")
	public EmployeeDTO updateDocuments(@PathVariable String employeeId, @RequestParam MultipartFile profilePic)
			throws IOException {
		return employeeService.updateDocumentDetails(employeeId, profilePic);
	}

	//////////////////////////// Family Dto
	//////////////////////////// Update//////////////////////////////////////
	@PutMapping("/update/family/{empId}")
	public EmployeeDTO updatefamily(@PathVariable long empId, @RequestBody FamilyDto familyDto) {
		return employeeService.updatefamilyDetails(empId, familyDto);
	}

	//////////////////////////// Higher Qualification Dto
	//////////////////////////// Update//////////////////////////////////////
	@PutMapping("/update/highest/{empId}")
	public EmployeeDTO updatehighest(@PathVariable long empId,
			@RequestBody HighestQualificationDto highestQualificationDto) {
		return employeeService.updatehigherDetails(empId, highestQualificationDto);
	}

	//////////////////////////// Personal Qualification Dto
	//////////////////////////// Update//////////////////////////////////////
	@PutMapping("/update/personal/{empId}")
	public EmployeeDTO updatepersonal(@PathVariable long empId, @RequestBody PersonalDto personalDto) {
		return employeeService.updatepersonalDetails(empId, personalDto);
	}

	/////////////////////////// Previous Qualification Dto
	/////////////////////////// Update//////////////////////////////////////
	@PutMapping("/update/previous/{empId}")
	public EmployeeDTO updateprevious(@PathVariable long empId,
			@RequestBody PreviousExperienceDto previousExperienceDto) {
		return employeeService.updatepreviousDetails(empId, previousExperienceDto);
	}

	/////////////////////////// Bank Dto
	/////////////////////////// Update//////////////////////////////////////
	@PutMapping("/update/bank/{empId}")
	public EmployeeDTO updatebank(@PathVariable long empId, @RequestBody BankDto bankDto) {
		return employeeService.updateBankDetails(empId, bankDto);
	}

	////////////////////// Get Count Of employee on
	////////////////////// Organisation//////////////////////////
	@GetMapping("/count/by-organisation/{orgId}")
	public long getTotalEmployeeCountByOrganisation(@PathVariable long orgId) {
		return employeeService.getTotalEmployeeCountByOrganisation(orgId);
	}

	@DeleteMapping("/delete/{employeeId}")
	public void deleteByEmployeeId(@PathVariable String employeeId) {
		employeeService.deleteEmployeeId(employeeId);
	}

	@PatchMapping("partial/update/{employeeId}")
	public ResponseEntity<EmployeeDTO> partiallyUpdateEmployee(@PathVariable String employeeId,
			@RequestBody EmployeeRegUpdateDto employeeUpdateDTO) {
		EmployeeDTO updatedEmployee = employeeService.updateEmployeePartially(employeeId, employeeUpdateDTO);
		return ResponseEntity.ok(updatedEmployee);
	}

	@PatchMapping("employeeWorkStatus/update/{employeeId}")
	public ResponseEntity<String> partiallyUpdateEmployeeWorkStatus(@PathVariable String employeeId,
			@RequestParam String status) {
		employeeService.partiallyUpdateEmployeeWorkStatus(employeeId, status);
		return ResponseEntity.ok("Employee WorkStatus update successfully");
	}

}