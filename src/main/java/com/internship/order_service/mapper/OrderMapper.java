package com.internship.order_service.mapper;

import com.internship.order_service.dto.OrderDTO;
import com.internship.order_service.dto.OrderDTOWithUser;
import com.internship.order_service.model.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {OrderItemMapper.class})
public interface OrderMapper {
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "items", source = "items")
    Order toEntity(OrderDTO dto);

    @Mapping(target = "user", ignore = true)
    @Mapping(target = "userEmail", ignore = true)
    @Mapping(target = "items", source = "items")
    OrderDTOWithUser toDTOWithUser(Order entity);
}