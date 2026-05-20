package com.example.Hr.Hrbp.emailOTPverification;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;


@Service
public class EmailService {
	
	
	@Autowired
	JavaMailSender javaMailSender;
    
	
	public void sendEmail(String to,String firstName, String subject, String password, String employeeId, String companyName, String websiteLink, String companyEmailId) throws MessagingException {
	    MimeMessage message = javaMailSender.createMimeMessage();
	    MimeMessageHelper helper = new MimeMessageHelper(message, true);
	    
	    
	    // Construct the email body with dynamic content
	    
	    String body = "<p>Dear "+ firstName + ",</p> "			
	                + "<p>Welcome to <strong>" + companyName + "</strong>!</p>"
	                + "<p>Your employee ID is: <strong>" + employeeId + "</strong></p>"
	                + "<p>Your temporary password is: <strong>" + password + "</strong></p>"
	                + "<p>Please log in to your account at your earliest convenience and update your password to ensure your account's security.</p>"
	                + "<p>You can access your account by visiting our website: <a href=\"https://www.hrbppayroll.com\">HRBP Payroll Portal</a>.</p>"  
	                + "<p>If you encounter any issues or need further assistance, feel free to reach out to our support team at <a href=\"mailto:" + companyEmailId + "\">" + companyEmailId + "</a>.</p>"
	                + "<p>We look forward to a successful partnership and wish you all the best in your journey with " + companyName + ".</p>"
	                + "<p>Best regards,<br/>"
	                + companyName + "</p>";

	    // Set the recipient, subject, and body of the email
	    helper.setTo(to);
	    helper.setSubject(subject);  
	    helper.setText(body, true);  
	    // Send the email
	    javaMailSender.send(message);
	}
	
	
	public void sendNotificationEmail(String to,String firstName) throws MessagingException {
	    MimeMessage message = javaMailSender.createMimeMessage();
	    MimeMessageHelper helper = new MimeMessageHelper(message, true);
	    
	    
	    // Construct the email body with dynamic content
	    
	    String body = "<p>Dear "+ firstName + ",</p> "			
	                + "<p>Punch in within 15 minutes to avoid delays</p>";
	               

	    // Set the recipient, subject, and body of the email
	    helper.setTo(to);
	    helper.setSubject("Attendance Remainder");  
	    helper.setText(body, true);  
	    // Send the email
	    javaMailSender.send(message);
	}
	
	public void attendanceRemainder(String to,String subject,String body) throws MessagingException {
	    MimeMessage message = javaMailSender.createMimeMessage();
	    MimeMessageHelper helper = new MimeMessageHelper(message, true);
	  
	    helper.setTo(to);
	    helper.setSubject(subject);  
	    helper.setText(body, true);  
	    // Send the email
	    javaMailSender.send(message);
	}


	
	public void sendEmailOrganisation(String to, String subject, String password, String companyName, String websiteLink) throws MessagingException {
	    MimeMessage message = javaMailSender.createMimeMessage();
	    MimeMessageHelper helper = new MimeMessageHelper(message, true);

	    // Example professional subject line
	    String emailSubject = "Welcome to HRBP Payroll: Your Registration is Complete and Ready to Get Started!";

	    String body = "<p> Welcome!,</p>" 
	                + "<p>We are delighted to invite you to HRBP software. Congratulations on successfully registering your organization with us.</p>"
	                + "<p>To help you get started, please find your account details below:</p>"
	                + "<ul>"
	                + "<li><strong>Username:</strong> " + to + "</li>"
	                + "<li><strong>Temporary Password:</strong> " + password + "</li>"
	                + "</ul>"
	                + "<p>Please log in to your account at your earliest convenience and update your password to ensure your account's security.</p>"
	                + "<p>You can access your account by visiting our website: <a href=\"https://www.hrbppayroll.com\">HRBP Payroll Portal</a>.</p>"
	                + "<p>If you encounter any issues or need further assistance, feel free to reach out to our support team at <a href=\"mailto:info@hrbppayroll.com\">info@hrbppayroll.com</a>.</p>"
	                + "<p>We look forward to a successful partnership and wish you all the best in your journey with " + companyName + ".</p>"
	                + "<p>Best regards,<br/>"
	                + "HRBP PAYROLL<br/> </p>";

	    helper.setTo(to);
	    helper.setSubject(emailSubject);  // Use the professional subject line here
	    helper.setText(body, true);  // Set the second parameter to 'true' to enable HTML content

	    javaMailSender.send(message);
	}


}
