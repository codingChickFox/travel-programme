package com.travelmanager.mapper;

import com.travelmanager.dto.TravelGroupDTO;
import com.travelmanager.entity.TravelGroup;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TravelGroupMapper {
    
    TravelGroupDTO toDto(TravelGroup travelGroup);
    
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    TravelGroup toEntity(TravelGroupDTO dto);
}
