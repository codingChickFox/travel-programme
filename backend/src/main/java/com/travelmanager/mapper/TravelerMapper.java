package com.travelmanager.mapper;

import com.travelmanager.dto.TravelerDTO;
import com.travelmanager.dto.TravelerPublicDTO;
import com.travelmanager.entity.Traveler;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TravelerMapper {
    
    @Mapping(source = "travel.id", target = "travelId")
    @Mapping(source = "user.id", target = "userId")
    TravelerDTO toDto(Traveler traveler);
    
    @Mapping(source = "travel.id", target = "travelId")
    TravelerPublicDTO toPublicDto(Traveler traveler);
    
    @Mapping(target = "travel", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Traveler toEntity(TravelerDTO dto);
}
