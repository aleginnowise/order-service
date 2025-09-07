package com.internship.order_service.dto;

import com.internship.order_service.model.OrderStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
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
public class OrderDTO {
    private UUID id;

    @NotBlank
    @Email
    private String userEmail;

    @NotNull
    private OrderStatus status;

    private OffsetDateTime creationDate;

    @NotEmpty
    private List<@Valid OrderItemDTO> items;
}