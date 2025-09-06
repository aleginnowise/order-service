package com.internship.order_service.dto;

import com.internship.order_service.model.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class OrderWithUserDTO {
    private UUID id;
    private String userEmail;
    private OrderStatus status;
    private OffsetDateTime creationDate;
    private List<OrderItemDTO> items;
    private UserDTO user;

    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    @Setter
    public static class UserDTO {
        private UUID id;
        private String name;
        private String surname;
        private String email;
    }
}