package com.internship.order_service.service;

import com.internship.order_service.dto.OrderDTO;
import com.internship.order_service.dto.OrderDTOWithUser;
import com.internship.order_service.model.OrderStatus;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface OrderService {
    OrderDTOWithUser create(OrderDTO dto);
    OrderDTOWithUser get(UUID id);
    List<OrderDTOWithUser> getByIds(Collection<UUID> ids);
    List<OrderDTOWithUser> getByStatuses(Collection<OrderStatus> statuses);
    OrderDTOWithUser update(UUID id, OrderDTO dto);
    void delete(UUID id);
}