package com.travelmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlightCostDTO {
    private Long id;
    private String bookingReference;
    private String flightCompany;
    private BigDecimal totalAmount;
    private LocalDate expenseDate;
    private Long travelId;
    private Long travelGroupId;
    private List<Long> travelerIds;
    private List<TravelerSplitDTO> travelerSplits;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TravelerSplitDTO {
        private Long travelerId;
        private BigDecimal amount;
        private Boolean manualOverride;
    }
}
