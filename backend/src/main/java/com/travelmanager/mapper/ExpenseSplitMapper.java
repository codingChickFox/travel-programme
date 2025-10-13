package com.travelmanager.mapper;

import com.travelmanager.dto.ExpenseSplitDTO;
import com.travelmanager.entity.ExpenseSplit;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ExpenseSplitMapper {
    
    @Mapping(source = "expense.id", target = "expenseId")
    @Mapping(source = "traveler.id", target = "travelerId")
    ExpenseSplitDTO toDto(ExpenseSplit expenseSplit);
    
    @Mapping(target = "expense", ignore = true)
    @Mapping(target = "traveler", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    ExpenseSplit toEntity(ExpenseSplitDTO dto);
}
