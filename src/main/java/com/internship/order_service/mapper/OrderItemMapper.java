package com.internship.order_service.mapper;

import com.internship.order_service.dto.OrderItemDTO;
import com.internship.order_service.model.Item;
import com.internship.order_service.model.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface OrderItemMapper {
    @Mapping(source = "itemId", target = "item")
    @Mapping(target = "order", ignore = true)
    OrderItem toEntity(OrderItemDTO dto);

    @Mapping(source = "item.id", target = "itemId")
    OrderItemDTO toDTO(OrderItem entity);

    default Item map(UUID id) {
        if (id == null) return null;
        Item i = new Item();
        i.setId(id);
        return i;
    }

    default UUID map(Item item) {
        return item != null ? item.getId() : null;
    }
}