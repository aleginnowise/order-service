package com.internship.order_service.service;

import com.internship.order_service.dto.OrderDTOWithUser;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import com.internship.order_service.security.AuthorizationHeaderProvider;

@Component
public class UserClient {
    private final RestClient restClient;
    private final String baseUrl;
    private final AuthorizationHeaderProvider headerProvider;

    public UserClient(@Value("${user.service.base-url:http://localhost:8080}") String baseUrl,
                      AuthorizationHeaderProvider headerProvider) {
        this.baseUrl = baseUrl;
        this.headerProvider = headerProvider;
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public OrderDTOWithUser.UserDTO getByEmail(String email) {
        String auth = headerProvider.getAuthorization();
        ResponseEntity<OrderDTOWithUser.UserDTO> resp = restClient.get()
                .uri("/101FM/users/email/{email}", email)
                .headers(h -> { if (auth != null) h.set(HttpHeaders.AUTHORIZATION, auth); })
                .retrieve()
                .toEntity(OrderDTOWithUser.UserDTO.class);
        return resp.getBody();
    }

    public OrderDTOWithUser.UserDTO getById(UUID id) {
        String auth = headerProvider.getAuthorization();
        ResponseEntity<OrderDTOWithUser.UserDTO> resp = restClient.get()
                .uri("/101FM/users/{id}", id)
                .headers(h -> { if (auth != null) h.set(HttpHeaders.AUTHORIZATION, auth); })
                .retrieve()
                .toEntity(OrderDTOWithUser.UserDTO.class);
        return resp.getBody();
    }
}