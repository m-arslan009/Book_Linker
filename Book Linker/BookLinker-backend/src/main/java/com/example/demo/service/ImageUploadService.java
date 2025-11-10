package com.example.demo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;

@Service
public class ImageUploadService {
    
    @Value("${imgbb.api.key}")
    private String imgbbApiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public String uploadImage(MultipartFile imageFile) throws Exception {
        try {
            // Convert MultipartFile to Base64
            byte[] bytes = imageFile.getBytes();
            String base64Image = Base64.getEncoder().encodeToString(bytes);

            // Prepare request
            String uploadUrl = "https://api.imgbb.com/1/upload?key=" + imgbbApiKey;

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("image", base64Image);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            // Send request
            ResponseEntity<String> response = restTemplate.postForEntity(uploadUrl, requestEntity, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                // Extract the URL
                String responseBody = response.getBody();
                assert responseBody != null;

                // Use simple string parsing to extract URL
                int urlStart = responseBody.indexOf("\"url\":\"") + 7;
                int urlEnd = responseBody.indexOf("\"", urlStart);
                String imageUrl = responseBody.substring(urlStart, urlEnd);

                return imageUrl;
            } else {
                throw new Exception("Failed to upload image to ImgBB. Status Code: " + response.getStatusCode());
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("Error uploading image: " + e.getMessage());
        }
    }
    
}
