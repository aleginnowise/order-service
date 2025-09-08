package com.internship.order_service.service;

import com.internship.order_service.dto.OrderDTOWithUser;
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

    public OrderDTOWithUser.UserDTO getByEmail(String email) {
        ResponseEntity<OrderDTOWithUser.UserDTO> resp = restClient.get()
                .uri("/101FM/users/email/{email}", email)
                .retrieve()
                .toEntity(OrderDTOWithUser.UserDTO.class);
        return resp.getBody();
    }

    public OrderDTOWithUser.UserDTO getById(UUID id) {
        ResponseEntity<OrderDTOWithUser.UserDTO> resp = restClient.get()
                .uri("/101FM/users/{id}", id)
                .retrieve()
                .toEntity(OrderDTOWithUser.UserDTO.class);
        return resp.getBody();
    }
}