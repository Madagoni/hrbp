package com.example.Hr.Hrbp.Attendance;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class GeocodingService {

	public String getAddress(double latitude, double longitude) {
	    // Normalize the latitude and longitude to a fixed precision
	    latitude = Math.round(latitude * 1000000.0) / 1000000.0;
	    longitude = Math.round(longitude * 1000000.0) / 1000000.0;

	    String url = UriComponentsBuilder.fromHttpUrl("https://nominatim.openstreetmap.org/reverse")
	            .queryParam("format", "json")
	            .queryParam("lat", latitude)
	            .queryParam("lon", longitude)
	            .queryParam("addressdetails", 1) // Get detailed address
	            .queryParam("zoom", 18) // Higher zoom for better accuracy
	            .toUriString();

	    RestTemplate restTemplate = new RestTemplate();
	    
	    // Set HTTP Headers
	    HttpHeaders headers = new HttpHeaders();
	    headers.set("User-Agent", "MyJavaApp/1.0 (maptechnos25@gmail.com)"); // Your email added
	    headers.setContentType(MediaType.APPLICATION_JSON);
	    
	    HttpEntity<String> entity = new HttpEntity<>(headers);

	    ResponseEntity<NominatimResponse> response = restTemplate.exchange(url, HttpMethod.GET, entity, NominatimResponse.class);

	    if (response.getBody() != null && response.getBody().getDisplay_name() != null) {
	        return response.getBody().getDisplay_name();
	    } else {
	        return "Address not found";
	    }
	} 
}

class NominatimResponse {
    private String display_name;

    public String getDisplay_name() {
        return display_name;
    }

    public void setDisplay_name(String display_name) {
        this.display_name = display_name;
    }
}