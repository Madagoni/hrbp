package com.example.Hr.Hrbp.Organisation;
 
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

import javax.imageio.ImageIO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import com.example.Hr.Hrbp.Authentication.auth.AuthenticationResponse;
import com.example.Hr.Hrbp.Authentication.user.Role;
import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.WriterProperties;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import jakarta.mail.MessagingException;
 
 
@RestController
 
@RequestMapping("api/organisation")
public class OrganisationController {
	@Autowired
	public OrganisationService organisationservice;
	@Autowired
	public EmployeeRegService employeeService;
    @PostMapping("/saveOrganisation")
    public AuthenticationResponse saveOrganisation(@RequestParam String companyName,
                                                   @RequestParam MultipartFile companyLogo,
                                                   @RequestParam(required = false) MultipartFile companyStamp,
                                                   @RequestParam String companyAddress,
                                                   @RequestParam(required = false) String primaryContact,
                                                   @RequestParam String secondaryContact,
                                                   @RequestParam String gstIn,
                                                   @RequestParam String businessType,
                                                   @RequestParam String state,
                                                   @RequestParam String companyEmailId,
                                                   @RequestParam String city,
                                                   @RequestParam String pincode,
                                                   @RequestParam double radius,
                                                   Role role) throws IOException, MessagingException {

        OrganisationEntity organisation = new OrganisationEntity();
        organisation.setCompanyName(companyName);
        organisation.setCompanyEmailId(companyEmailId);
        organisation.setCompanyAddress(companyAddress);
        organisation.setPrimaryContact(primaryContact);
        organisation.setSecondaryContact(secondaryContact);
        organisation.setGstIn(gstIn);
        organisation.setBusinessType(businessType);
        organisation.setState(state);
        organisation.setCity(city);
        organisation.setRole(role);
        organisation.setPincode(pincode);
        organisation.setRadius(radius);

        if (companyLogo != null && !companyLogo.isEmpty()) {
            organisation.setCompanyLogo(compressImage(companyLogo));
        }

        if (companyStamp != null && !companyStamp.isEmpty()) {
            organisation.setCompanyStamp(compressImage(companyStamp));
        }
        String fullAddress = companyAddress + ", " + city + ", " + state + ", " + pincode;
        
        double[] latLong = getLatLongFromAddress(fullAddress);
        System.out.println("latitude :"+latLong[0]);
        System.out.println("latitude :"+latLong[1]);
        organisation.setLatitude(latLong[0]);
        organisation.setLongitude(latLong[1]);

        return organisationservice.saveOrganisation(organisation);
    }
    
    public static double[] getLatLongFromAddress(String address) {
        try {
            // Encode address to handle spaces & special characters
            String encodedAddress = URLEncoder.encode(address, StandardCharsets.UTF_8);
            
            // Build API URL
            String url = UriComponentsBuilder.fromHttpUrl("https://nominatim.openstreetmap.org/search")
                    .queryParam("q", encodedAddress)
                    .queryParam("format", "json")
                    .queryParam("limit", 1) // Get only one result
                    .toUriString();

            System.out.println("Requesting URL: " + url); // Debugging

            RestTemplate restTemplate = new RestTemplate();

            // Set HTTP headers
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "HRBP-GeoService/1.0 (support@hrbppayroll.com)"); // Required
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

            System.out.println("Response: " + response.getBody()); // Debugging

            // Parse JSON response
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode root = objectMapper.readTree(response.getBody());

            if (root.isArray() && root.size() > 0) {
                double latitude = root.get(0).get("lat").asDouble();
                double longitude = root.get(0).get("lon").asDouble();
                return new double[]{latitude, longitude};
            } else {
                System.out.println("No results found for address: " + address);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new double[]{0.0, 0.0}; // Default if lookup fails
    }

    // Method to compress an image
    private byte[] compressImage(MultipartFile imageFile) throws IOException {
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
	
	@GetMapping("/{OrgId}")
	public Optional<OrganisationEntity> getByOrganisation(@PathVariable("OrgId") long OrgId) {
		Optional<OrganisationEntity> organisation = organisationservice.getByOrganisationId(OrgId);
		return organisation;
	}
	@GetMapping("/getAll")
	public List<OrganisationEntity> getByAllOrganisations(){
		List<OrganisationEntity> organisations = organisationservice.getAllOrganisations();
		return organisations;
	}

 
	@PatchMapping("/update/{OrgId}")
	public ResponseEntity<OrganisationEntity> updatePartiallyOrgansiation(@PathVariable long OrgId,
			@RequestBody OrganisationEntity Organisation) throws IOException {
		OrganisationEntity updateOrg = organisationservice.partialUpdate(OrgId,Organisation);
		return ResponseEntity.ok(updateOrg);
	}
	
	@PatchMapping("/organisation/{OrgId}")
	public OrganisationEntity updateOrganisation(
	    @PathVariable long OrgId,
	    @RequestParam(required = false) MultipartFile companyLogo, 
	    @RequestParam(required = false) MultipartFile companyStamp) throws IOException {
	    return organisationservice.updateOrganisationDetails(OrgId, companyLogo, companyStamp);
	}
	@DeleteMapping("/{OrgId}")
	public void deleteByOrganisationId(@PathVariable("OrgId") long OrgId) {
		organisationservice.deleteByOrganisationId(OrgId);
	}
	@PostMapping("/changepassword/{companyEmailId}/{oldPassword}/{newPassword}")
    public ResponseEntity<?> changePassword(@PathVariable String companyEmailId, @PathVariable String oldPassword, @PathVariable String newPassword) {
        boolean isChanged = organisationservice.changeOrganisationPassword(companyEmailId, oldPassword, newPassword);
        if (isChanged) {
            return ResponseEntity.ok("Password changed successfully");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Old Password is incorrect or Organisation not found");
        }
    }
}