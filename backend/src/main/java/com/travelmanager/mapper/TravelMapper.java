package com.travelmanager.mapper;

import com.travelmanager.dto.TravelDTO;
import com.travelmanager.entity.Travel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TravelMapper {
    
    TravelDTO toDto(Travel travel);
    
    @Mapping(target = "travelers", ignore = true)
    @Mapping(target = "expenses", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Travel toEntity(TravelDTO dto);
}
