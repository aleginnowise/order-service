package com.internship.order_service.controller;

import com.internship.order_service.dto.OrderDTO;
import com.internship.order_service.dto.OrderDTOWithUser;
import com.internship.order_service.model.OrderStatus;
import com.internship.order_service.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@Validated
@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderDTOWithUser> create(@Valid @RequestBody OrderDTO dto) {
        OrderDTOWithUser created = orderService.create(dto);
        return ResponseEntity.created(URI.create("/orders/" + created.getId())).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDTOWithUser> get(@PathVariable UUID id) {
        return ResponseEntity.ok(orderService.get(id));
    }

    @GetMapping(params = "ids")
    public ResponseEntity<List<OrderDTOWithUser>> getByIds(@RequestParam List<UUID> ids) {
        return ResponseEntity.ok(orderService.getByIds(ids));
    }

    @GetMapping(params = "statuses")
    public ResponseEntity<List<OrderDTOWithUser>> getByStatuses(@RequestParam List<OrderStatus> statuses) {
        return ResponseEntity.ok(orderService.getByStatuses(statuses));
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrderDTOWithUser> update(@PathVariable UUID id, @Valid @RequestBody OrderDTO dto) {
        return ResponseEntity.ok(orderService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        orderService.delete(id);
        return ResponseEntity.noContent().build();
    }
}