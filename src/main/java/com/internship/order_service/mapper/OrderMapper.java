package com.internship.order_service.mapper;

import com.internship.order_service.dto.OrderDTO;
import com.internship.order_service.dto.OrderItemDTO;
import com.internship.order_service.dto.OrderWithUserDTO;
import com.internship.order_service.model.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {OrderItemMapper.class})
public interface OrderMapper {
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "items", source = "items")
    Order toEntity(OrderDTO dto);

    @Mapping(target = "userEmail", ignore = true)
    @Mapping(target = "items", source = "items")
    OrderDTO toDTO(Order entity);

    @Mapping(target = "user", ignore = true)
    @Mapping(target = "userEmail", ignore = true)
    @Mapping(target = "items", source = "items")
    OrderWithUserDTO toWithUserDTO(Order entity);

    List<OrderItemDTO> mapItems(com.internship.order_service.model.Order order);
}