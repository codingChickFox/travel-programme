package com.travelmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseSplitDTO {
    private Long id;
    private Long expenseId;
    private Long travelerId;
    private BigDecimal amount;
    private Boolean manualOverride;
}
