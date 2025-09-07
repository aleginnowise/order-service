package com.internship.order_service.service;

import com.internship.order_service.dto.OrderDTO;
import com.internship.order_service.dto.OrderItemDTO;
import com.internship.order_service.dto.OrderWithUserDTO;
import com.internship.order_service.mapper.OrderItemMapper;
import com.internship.order_service.mapper.OrderMapper;
import com.internship.order_service.model.Order;
import com.internship.order_service.model.OrderItem;
import com.internship.order_service.model.OrderStatus;
import com.internship.order_service.repository.ItemRepository;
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
    private final ItemRepository itemRepository;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final UserClient userClient;

    public OrderServiceImpl(OrderRepository orderRepository,
                            ItemRepository itemRepository,
                            OrderMapper orderMapper,
                            OrderItemMapper orderItemMapper,
                            UserClient userClient) {
        this.orderRepository = orderRepository;
        this.itemRepository = itemRepository;
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.userClient = userClient;
    }

    @Override
    @Transactional
    public OrderWithUserDTO create(OrderDTO dto) {
        Order entity = orderMapper.toEntity(dto);
        entity.setCreationDate(OffsetDateTime.now());
        entity.setStatus(dto.getStatus());
        entity.setUserId(resolveUserIdByEmail(dto.getUserEmail()));
        entity.setItems(mapItems(dto.getItems(), entity));
        Order saved = orderRepository.save(entity);
        return enrichWithUser(orderMapper.toWithUserDTO(saved), dto.getUserEmail());
    }

    @Override
    public OrderWithUserDTO get(UUID id) {
        Order order = orderRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("order_not_found"));
        OrderWithUserDTO dto = orderMapper.toWithUserDTO(order);
        if (order.getUserId() != null) {
            OrderWithUserDTO.UserDTO user = userClient.getById(order.getUserId());
            dto.setUser(user);
            dto.setUserEmail(user != null ? user.getEmail() : null);
        }
        return dto;
    }

    @Override
    public List<OrderWithUserDTO> getByIds(Collection<UUID> ids) {
        return orderRepository.findAllById(ids).stream()
                .map(o -> {
                    OrderWithUserDTO dto = orderMapper.toWithUserDTO(o);
                    if (o.getUserId() != null) {
                        OrderWithUserDTO.UserDTO user = userClient.getById(o.getUserId());
                        dto.setUser(user);
                        dto.setUserEmail(user != null ? user.getEmail() : null);
                    }
                    return dto;
                })
                .toList();
    }

    @Override
    public List<OrderWithUserDTO> getByStatuses(Collection<OrderStatus> statuses) {
        return orderRepository.findAllByStatusIn(statuses).stream()
                .map(o -> {
                    OrderWithUserDTO dto = orderMapper.toWithUserDTO(o);
                    if (o.getUserId() != null) {
                        OrderWithUserDTO.UserDTO user = userClient.getById(o.getUserId());
                        dto.setUser(user);
                        dto.setUserEmail(user != null ? user.getEmail() : null);
                    }
                    return dto;
                })
                .toList();
    }

    @Override
    @Transactional
    public OrderWithUserDTO update(UUID id, OrderDTO dto) {
        Order existing = orderRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("order_not_found"));
        existing.setStatus(dto.getStatus());
        if (dto.getUserEmail() != null) {
            existing.setUserId(resolveUserIdByEmail(dto.getUserEmail()));
        }
        existing.getItems().clear();
        existing.getItems().addAll(mapItems(dto.getItems(), existing));
        Order saved = orderRepository.save(existing);
        return enrichWithUser(orderMapper.toWithUserDTO(saved), dto.getUserEmail());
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
        OrderWithUserDTO.UserDTO user = userClient.getByEmail(email);
        return user != null ? user.getId() : null;
    }

    private OrderWithUserDTO enrichWithUser(OrderWithUserDTO dto, String emailOverride) {
        String email = emailOverride != null ? emailOverride : dto.getUser() != null ? dto.getUser().getEmail() : null;
        if (email == null) return dto;
        OrderWithUserDTO.UserDTO user = userClient.getByEmail(email);
        dto.setUserEmail(email);
        dto.setUser(user);
        return dto;
    }
}