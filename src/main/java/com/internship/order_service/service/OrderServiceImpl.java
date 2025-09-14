package com.internship.order_service.service;

import com.internship.order_service.dto.OrderDTO;
import com.internship.order_service.dto.OrderItemDTO;
import com.internship.order_service.dto.OrderDTOWithUser;
import com.internship.order_service.mapper.OrderItemMapper;
import com.internship.order_service.mapper.OrderMapper;
import com.internship.order_service.model.Order;
import com.internship.order_service.model.OrderItem;
import com.internship.order_service.model.OrderStatus;
import com.internship.order_service.repository.OrderRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final UserClient userClient;

    public OrderServiceImpl(OrderRepository orderRepository,
                            OrderMapper orderMapper,
                            OrderItemMapper orderItemMapper,
                            UserClient userClient) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.userClient = userClient;
    }

    @Override
    @Transactional
    public OrderDTOWithUser create(OrderDTO dto) {
        Order entity = orderMapper.toEntity(dto);
        entity.setCreationDate(OffsetDateTime.now());
        entity.setStatus(dto.getStatus());
        entity.setUserId(resolveUserIdByEmail(dto.getUserEmail()));
        entity.setItems(mapItems(dto.getItems(), entity));
        Order saved = orderRepository.save(entity);
        return enrichWithUser(orderMapper.toDTOWithUser(saved), dto.getUserEmail());
    }

    @Override
    public OrderDTOWithUser get(UUID id) {
        Order order = orderRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("order_not_found"));
        return mapAndEnrichByUserId(order);
    }

    @Override
    public List<OrderDTOWithUser> getByIds(Collection<UUID> ids) {
        return orderRepository.findAllById(ids).stream()
                .map(this::mapAndEnrichByUserId)
                .toList();
    }

    @Override
    public List<OrderDTOWithUser> getByStatuses(Collection<OrderStatus> statuses) {
        return orderRepository.findAllByStatusIn(statuses).stream()
                .map(this::mapAndEnrichByUserId)
                .toList();
    }

    @Override
    @Transactional
    public OrderDTOWithUser update(UUID id, OrderDTO dto) {
        Order existing = orderRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("order_not_found"));
        existing.setStatus(dto.getStatus());
        if (dto.getUserEmail() != null) {
            existing.setUserId(resolveUserIdByEmail(dto.getUserEmail()));
        }
        existing.getItems().clear();
        existing.getItems().addAll(mapItems(dto.getItems(), existing));
        Order saved = orderRepository.save(existing);
        return enrichWithUser(orderMapper.toDTOWithUser(saved), dto.getUserEmail());
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        if (!orderRepository.existsById(id)) throw new EntityNotFoundException("order_not_found");
        orderRepository.deleteById(id);
    }

    private List<OrderItem> mapItems(List<OrderItemDTO> items, Order parent) {
        return items.stream().map(orderItemMapper::toEntity).peek(oi -> oi.setOrder(parent)).toList();
    }

    private UUID resolveUserIdByEmail(String email) {
        if (email == null) return null;
        OrderDTOWithUser.UserDTO user = userClient.getByEmail(email);
        return user != null ? user.getId() : null;
    }

    private OrderDTOWithUser enrichWithUser(OrderDTOWithUser dto, String emailOverride) {
        String email = emailOverride != null ? emailOverride : dto.getUser() != null ? dto.getUser().getEmail() : null;
        if (email == null) return dto;
        OrderDTOWithUser.UserDTO user = userClient.getByEmail(email);
        dto.setUserEmail(email);
        dto.setUser(user);
        return dto;
    }

    private OrderDTOWithUser mapAndEnrichByUserId(Order order) {
        OrderDTOWithUser dto = orderMapper.toDTOWithUser(order);
        UUID userId = order.getUserId();
        if (userId == null) return dto;
        OrderDTOWithUser.UserDTO user = userClient.getById(userId);
        dto.setUser(user);
        dto.setUserEmail(user != null ? user.getEmail() : null);
        return dto;
    }
}