package com.dico.project.projectservice.clients;

import com.dico.project.projectservice.payload.response.TechnicianDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;

@Service
public class AuthServiceClient {

    private final RestTemplate restTemplate;

    @Value("${auth-service.url}")
    private String authServiceUrl;

    public AuthServiceClient(RestTemplate restTemplate) { // <-- Spring inyecta la instancia de RestTemplate
        this.restTemplate = restTemplate;
    }

    public List<TechnicianDTO> getTechnicians(String authorizationHeader) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authorizationHeader);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        String url = authServiceUrl + "/api/auth/technicians";

        try {
            ResponseEntity<List<TechnicianDTO>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<List<TechnicianDTO>>() {}
            );

            return response.getBody();
        } catch (Exception e) {
            System.err.println("Error al llamar al auth-service: " + e.getMessage());
            return Collections.emptyList();
        }
    }
}