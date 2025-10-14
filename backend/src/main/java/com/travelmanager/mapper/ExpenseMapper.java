package com.travelmanager.mapper;

import com.travelmanager.dto.ExpenseDTO;
import com.travelmanager.entity.Expense;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ExpenseMapper {
    
    @Mapping(source = "travel.id", target = "travelId")
    @Mapping(source = "travelGroup.id", target = "travelGroupId")
    ExpenseDTO toDto(Expense expense);
    
    @Mapping(target = "travel", ignore = true)
    @Mapping(target = "travelGroup", ignore = true)
    @Mapping(target = "expenseSplits", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Expense toEntity(ExpenseDTO dto);
}
