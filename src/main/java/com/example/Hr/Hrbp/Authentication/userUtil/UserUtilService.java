package com.example.Hr.Hrbp.Authentication.userUtil;


import com.example.Hr.Hrbp.Authentication.user.Role;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntity;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegRepository;
import com.example.Hr.Hrbp.Managers.ManagerRepo;
import com.example.Hr.Hrbp.Managers.Managers;
import com.example.Hr.Hrbp.Organisation.OrganisationEntity;
import com.example.Hr.Hrbp.Organisation.OrganisationRepository;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.WriterProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class UserUtilService {
	
	



    private static final int PASSWORD_LENGTH = 8;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();



    @Autowired
    private OrganisationRepository organisationRepository;
    @Autowired
    private JavaMailSender mailSender;
    @Autowired
    private EmployeeRegRepository employeeRegRepository;
	@Autowired
	private ManagerRepo managersRepo;







    // Generate a random password
    public String generateRandomPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVXYZabcdefghijklmnopqrstuvwxyz1234567890";
        Random random = new Random();
        StringBuilder sb = new StringBuilder(PASSWORD_LENGTH);
        for (int i = 0; i < PASSWORD_LENGTH; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    // Verify if the provided old password matches the stored (hashed) password for the user
    public boolean verifyOldPassword(String email, String oldPassword) {

        // Organization
        Optional<OrganisationEntity> organizationOpt = organisationRepository.findByCompanyEmailId(email);
       
        Optional<EmployeeRegEntity> emp =employeeRegRepository.findByEmailId(email);
        
        Optional<Managers> managers =managersRepo.findByEmailId(email);

        
        if (organizationOpt.isPresent() && passwordEncoder.matches(oldPassword, organizationOpt.get().getPassword())) {
        	 System.out.println("checking org");
        	return true;
        }
        
        
        if(emp.isPresent() && passwordEncoder.matches(oldPassword, emp.get().getPassword())) {
        	System.out.println("checking emp");
         return true;
        }

        if(managers.isPresent() && passwordEncoder.matches(oldPassword, managers.get().getPassword())) {
        	System.out.println("checking emp");
         return true;
        }


        return false;
    }

    // Update the password in the corresponding repository based on the user role
    public void updatePasswordInRepository(String email, String newPassword, Role role) {
        String encodedPassword = passwordEncoder.encode(newPassword);

        switch (role) {
            case ORGANIZATION:
                organisationRepository.findByCompanyEmailId(email).ifPresent(organization -> {
                    organization.setPassword(encodedPassword);
                    organisationRepository.save(organization);
                });
                break;

            case MANAGERS:
                managersRepo.findByEmailId(email).ifPresent(manager -> {
                    manager.setPassword(encodedPassword);
                    managersRepo.save(manager);
                });
                break;

            case EMPLOYEE:
                employeeRegRepository.findByEmailId(email).ifPresent(emp -> {
                    emp.setPassword(encodedPassword);
                    employeeRegRepository.save(emp);
                });
                break;

            default:
                throw new IllegalArgumentException("Unknown role: " + role);
        }
    }


    // Change password logic with new password validation and confirm password check
    public String changePassword(String email, String oldPassword, String newPassword, String confirmPassword,Role role) {
        if (newPassword.length() < PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Password must be at least " + PASSWORD_LENGTH + " characters long.");
        }

        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("New password and confirm password do not match.");
        }

        if (verifyOldPassword(email, oldPassword)) {
            updatePasswordInRepository(email, newPassword,role);
            return "Password successfully changed for email: " + email;
        } else {
            throw new IllegalArgumentException("Old password is incorrect.");
        }
    }


    public String generateUserRoleId(Role role) {
        String prefix;
        List<String> lastRoleIdList;
        Pageable pageable = PageRequest.of(0, 1);  // Fetch only the latest record

        // Determine the prefix and get the last role ID from the respective repository
        switch (role) {
            case ORGANIZATION:
                prefix = "ORG";
                lastRoleIdList = organisationRepository.findUserRoleIdByRole(pageable);
                break;
//            case EMPLOYEE:
//                prefix = "EMP";
//                lastRoleIdList =  employeeRegRepository.findUserRoleIdByRole(pageable);
//                break;

            default:
                throw new IllegalArgumentException("Unknown role: " + role);
        }
        // Determine the next ID number (default is 1)
        int nextId = 1;
        if (!lastRoleIdList.isEmpty()) {
            String lastRoleId = lastRoleIdList.get(0);
            String numericPart = lastRoleId.replace(prefix + "-", "");  // Extract the numeric part

            // Safely parse the numeric part
            try {
                nextId = Integer.parseInt(numericPart) + 1;  // Increment the number
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid numeric part in the last role ID: " + lastRoleId);
            }
        }

        // Format and return the new userRoleId with leading zeros (e.g., ADM-001)
        return String.format("%s-%03d", prefix, nextId);
    }





    // forgot password

    public  String forgotPassword(String email ){

        String newRandomGenPassword = generateRandomPassword();

        String encodedPassword = passwordEncoder.encode(newRandomGenPassword);


        // Organization
        if(organisationRepository.findByCompanyEmailId(email).isPresent()){
            OrganisationEntity organization = organisationRepository.findByCompanyEmailId(email).get();
            organization.setPassword(encodedPassword);
            organisationRepository.save(organization);
           sendEmail(organization.getCompanyEmailId(),newRandomGenPassword);
            return "success";

        }
        
        if(managersRepo.findByEmailId(email).isPresent()){
            Managers emp = managersRepo.findByEmailId(email).get();
            emp.setPassword(encodedPassword);
            managersRepo.save(emp);
            sendEmail(emp.getEmailId(),newRandomGenPassword);
            return "success";

        }

        // ADMISSION_FEE
        if(employeeRegRepository.findByEmailId(email).isPresent()){
            EmployeeRegEntity emp = employeeRegRepository.findByEmailId(email).get();
            emp.setPassword(encodedPassword);
            employeeRegRepository.save(emp);
            sendEmail(emp.getEmailId(),newRandomGenPassword);
            return "success";

        }

        return "Email not found!";

    }
    
    
    public  String forgotPasswordEmployee(String email ){

        String newRandomGenPassword = generateRandomPassword();

        String encodedPassword = passwordEncoder.encode(newRandomGenPassword);
        

        if(employeeRegRepository.findByEmailId(email).isPresent()){
            EmployeeRegEntity emp = employeeRegRepository.findByEmailId(email).get();
            emp.setPassword(encodedPassword);
            employeeRegRepository.save(emp);
            sendEmail(emp.getEmailId(),newRandomGenPassword);
            return "success";

        }

        return "Email not found!";

    }



    // send email

    public void sendEmail(String email, String newRandomGenPassword) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Account Registration - Your New Password");
            message.setText("Dear user,\n\nYour account has been successfully registered. "
                    + "Please use the following password to log in to your account:\n\n"
                    + newRandomGenPassword
                    + "\n\nFor security reasons, we recommend changing your password immediately after logging in."
                    + "\n\nBest regards,\nYour Company Team");

            // Send the email
            mailSender.send(message);

        } catch (MailException e) {
            // Handle mail-sending exceptions, log the error, or retry if necessary
            System.out.println("Failed to send email to " + email + ": " + e.getMessage());
            throw new IllegalStateException("Unable to send email at this time. Please try again later.");
        }
    }



    public void sendTicketEmailToTechnician(String email, String ticketNumber,String invoiceNumber, String companyName,
                                            String contactPersonName, String mobileNumber, String address, String purpose) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Ticket Raised Notification - Ticket Number: " + ticketNumber);
            message.setText(
                    "Dear Technician,\n\n" +
                            "A new ticket has been raised and assigned to you. Please find the details below:\n\n" +
                            "Ticket Number: " + ticketNumber + "\n" +
                            "Invoice Number: " + invoiceNumber + "\n" +
                            "Company Name: " + companyName + "\n" +
                            "Contact Person: " + contactPersonName + "\n" +
                            "Mobile Number: " + mobileNumber + "\n" +
                            "Address: " + address + "\n" +
                            "Purpose: " + purpose + "\n\n" +
                            "Please ensure that the necessary actions are taken to address the ticket promptly.\n\n" +
                            "Best regards,\n" +
                            "Your Company Team"
            );

            // Send the email
            mailSender.send(message);

        } catch (MailException e) {
            // Handle mail-sending exceptions, log the error, or retry if necessary
            System.err.println("Failed to send email to " + email + ": " + e.getMessage());
            throw new IllegalStateException("Unable to send email at this time. Please try again later.");
        }
    }




    // Method to compress an image
    public byte[] compressImage(MultipartFile imageFile) throws IOException {
        ByteArrayInputStream inputStream = new ByteArrayInputStream(imageFile.getBytes());
        BufferedImage image = ImageIO.read(inputStream);

        ByteArrayOutputStream compressedImageStream = new ByteArrayOutputStream();
        ImageIO.write(image, "jpg", compressedImageStream);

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



}
