package com.example.Hr.Hrbp.Authentication.userUtil;

import com.example.Hr.Hrbp.Authentication.user.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController("userUtilController")
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserUtilService userUtilService;

    // Endpoint to generate a random password for a user
    @GetMapping("/generate-password")
    public ResponseEntity<String> generatePassword() {
        String randomPassword = userUtilService.generateRandomPassword();
        return ResponseEntity.ok(randomPassword);
    }

    // Endpoint to change the password for a given user
    @PutMapping("/change-password")
    public ResponseEntity<String> changePassword(@RequestParam String email,
                                                 @RequestParam String oldPassword,
                                                 @RequestParam String newPassword,
                                                 @RequestParam String confirmPassword,
                                                 @RequestParam Role role) {
        try {
            String responseMessage = userUtilService.changePassword(email, oldPassword, newPassword, confirmPassword,role);
            return ResponseEntity.ok(responseMessage);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    // Endpoint to verify the old password before changing
    @PostMapping("/verify-password")
    public ResponseEntity<String> verifyPassword(
            @RequestParam String email,
            @RequestParam String oldPassword) {
        boolean isValid = userUtilService.verifyOldPassword(email, oldPassword);
        if (isValid) {
            return ResponseEntity.ok("Old password is valid.");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Old password is invalid.");
        }
    }

   //////////// organisation ////////////////
    
    @PutMapping("/forgot-password/organisation/{email}")
    public String forgotPassword(@PathVariable String email) {
        String responseMessage = userUtilService.forgotPassword(email);
        return responseMessage;
    }
    
    
    ///////////////////// employeee ///////////////
    @PutMapping("/forgot-password/employee/{email}")
    public String forgotPasswordEmployee(@PathVariable String email) {
        String responseMessage = userUtilService.forgotPasswordEmployee(email);
        return responseMessage;
    }



    @PutMapping("/forgotPassword/{email}")
    public String forgot(@PathVariable String email) {
        return userUtilService.forgotPassword(email);

     //   MailResponse response=new MailResponse();
      //  response.setEmail(email);

       
    }




}
