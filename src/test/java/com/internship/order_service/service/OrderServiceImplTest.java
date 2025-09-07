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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith({MockitoExtension.class, SpringExtension.class})
@SpringJUnitConfig(OrderServiceImplTest.TestMapperConfig.class)
class OrderServiceImplTest {

    @Mock
    OrderRepository orderRepository;
    @Mock
    ItemRepository itemRepository;
    @Mock
    UserClient userClient;

    @Autowired
    OrderItemMapper orderItemMapper;
    @Autowired
    OrderMapper orderMapper;

    OrderServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new OrderServiceImpl(orderRepository, itemRepository, orderMapper, orderItemMapper, userClient);
    }

    @Test
    void create_ShouldReturnOrderWithUser_WhenValidInput() {
        UUID userId = UUID.randomUUID();
        when(userClient.getByEmail("john@mail.com")).thenReturn(new OrderWithUserDTO.UserDTO(userId, "John", "Doe", "john@mail.com"));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setId(UUID.randomUUID());
            o.getItems().forEach(i -> i.setId(UUID.randomUUID()));
            return o;
        });

        OrderDTO dto = new OrderDTO();
        dto.setUserEmail("john@mail.com");
        dto.setStatus(OrderStatus.NEW);
        dto.setItems(List.of(new OrderItemDTO(null, UUID.randomUUID(), 2)));

        OrderWithUserDTO result = service.create(dto);

        assertThat(result.getId()).isNotNull();
        assertThat(result.getUser()).isNotNull();
        assertThat(result.getUserEmail()).isEqualTo("john@mail.com");
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void get_ShouldEnrichWithUser_WhenUserExists() {
        UUID userId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        Order order = new Order();
        order.setId(orderId);
        order.setUserId(userId);
        order.setStatus(OrderStatus.NEW);
        order.setItems(List.of(new OrderItem()));
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(userClient.getById(userId)).thenReturn(new OrderWithUserDTO.UserDTO(userId, "John", "Doe", "john@mail.com"));

        OrderWithUserDTO dto = service.get(orderId);

        assertThat(dto.getUser()).isNotNull();
        assertThat(dto.getUserEmail()).isEqualTo("john@mail.com");
    }

    @Test
    void getByIds_ShouldReturnList_WhenIdsProvided() {
        Order a = new Order(); a.setId(UUID.randomUUID());
        Order b = new Order(); b.setId(UUID.randomUUID());
        when(orderRepository.findAllById(any())).thenReturn(List.of(a, b));

        List<OrderWithUserDTO> list = service.getByIds(List.of(a.getId(), b.getId()));

        assertThat(list).hasSize(2);
    }

    @Test
    void getByStatuses_ShouldReturnList_WhenStatusesProvided() {
        Order a = new Order(); a.setId(UUID.randomUUID()); a.setStatus(OrderStatus.NEW);
        when(orderRepository.findAllByStatusIn(any())).thenReturn(List.of(a));

        List<OrderWithUserDTO> list = service.getByStatuses(List.of(OrderStatus.NEW));

        assertThat(list).hasSize(1);
    }

    @Test
    void update_ShouldReplaceItemsAndChangeStatus_WhenOrderExists() {
        UUID orderId = UUID.randomUUID();
        Order existing = new Order();
        existing.setId(orderId);
        existing.setStatus(OrderStatus.NEW);
        existing.setItems(new java.util.ArrayList<>(java.util.List.of(new OrderItem())));
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(existing));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userClient.getByEmail("john@mail.com")).thenReturn(new OrderWithUserDTO.UserDTO(UUID.randomUUID(), "John", "Doe", "john@mail.com"));

        OrderDTO dto = new OrderDTO();
        dto.setUserEmail("john@mail.com");
        dto.setStatus(OrderStatus.PROCESSING);
        dto.setItems(List.of(new OrderItemDTO(null, UUID.randomUUID(), 3)));

        OrderWithUserDTO out = service.update(orderId, dto);

        assertThat(out.getStatus()).isEqualTo(OrderStatus.PROCESSING);
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void delete_ShouldRemoveOrder_WhenOrderExists() {
        UUID id = UUID.randomUUID();
        when(orderRepository.existsById(id)).thenReturn(true);

        service.delete(id);

        verify(orderRepository).deleteById(id);
    }

    @Test
    void delete_ShouldThrow_WhenOrderNotFound() {
        UUID id = UUID.randomUUID();
        when(orderRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(id)).isInstanceOf(EntityNotFoundException.class);
    }

    @Configuration
    @ComponentScan("com.internship.order_service.mapper")
    static class TestMapperConfig { }
}