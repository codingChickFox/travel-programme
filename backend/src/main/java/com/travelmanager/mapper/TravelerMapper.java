package com.travelmanager.mapper;

import com.travelmanager.dto.TravelerDTO;
import com.travelmanager.dto.TravelerPublicDTO;
import com.travelmanager.entity.Traveler;
import com.travelmanager.entity.TravelGroup;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TravelerMapper {
    
    @Mapping(source = "travel.id", target = "travelId")
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "groups", target = "groupIds", qualifiedByName = "groupsToIds")
    TravelerDTO toDto(Traveler traveler);
    
    @Mapping(source = "travel.id", target = "travelId")
    TravelerPublicDTO toPublicDto(Traveler traveler);
    
    @Mapping(target = "travel", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "groups", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Traveler toEntity(TravelerDTO dto);
    
    @Named("groupsToIds")
    default Set<Long> groupsToIds(Set<TravelGroup> groups) {
        if (groups == null) return null;
        return groups.stream()
                .map(TravelGroup::getId)
                .collect(Collectors.toSet());
    }
}
