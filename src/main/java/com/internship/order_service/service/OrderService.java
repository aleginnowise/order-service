package com.internship.order_service.service;

import com.internship.order_service.dto.OrderDTO;
import com.internship.order_service.dto.OrderWithUserDTO;
import com.internship.order_service.model.OrderStatus;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface OrderService {
    OrderWithUserDTO create(OrderDTO dto);
    OrderWithUserDTO get(UUID id);
    List<OrderWithUserDTO> getByIds(Collection<UUID> ids);
    List<OrderWithUserDTO> getByStatuses(Collection<OrderStatus> statuses);
    OrderWithUserDTO update(UUID id, OrderDTO dto);
    void delete(UUID id);
}