package com.internship.order_service.mapper;

import com.internship.order_service.dto.ItemDTO;
import com.internship.order_service.model.Item;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ItemMapper {
    Item toEntity(ItemDTO dto);
    ItemDTO toDTO(Item entity);
}