package com.internship.order_service.service;

import com.internship.order_service.dto.OrderWithUserDTO;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class UserClient {
    private final RestClient restClient;
    private final String baseUrl;

    public UserClient(@Value("${user.service.base-url:http://localhost:8080}") String baseUrl) {
        this.baseUrl = baseUrl;
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public OrderWithUserDTO.UserDTO getByEmail(String email) {
        ResponseEntity<OrderWithUserDTO.UserDTO> resp = restClient.get()
                .uri("/101FM/users/email/{email}", email)
                .retrieve()
                .toEntity(OrderWithUserDTO.UserDTO.class);
        return resp.getBody();
    }

    public OrderWithUserDTO.UserDTO getById(UUID id) {
        ResponseEntity<OrderWithUserDTO.UserDTO> resp = restClient.get()
                .uri("/101FM/users/{id}", id)
                .retrieve()
                .toEntity(OrderWithUserDTO.UserDTO.class);
        return resp.getBody();
    }
}