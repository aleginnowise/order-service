package com.internship.order_service.repository;

import com.internship.order_service.model.Order;
import com.internship.order_service.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    List<Order> findAllByStatusIn(Collection<OrderStatus> statuses);
}