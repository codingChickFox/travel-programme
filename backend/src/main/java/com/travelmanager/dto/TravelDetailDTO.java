package com.travelmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TravelDetailDTO {
    private Long id;
    private String name;
    private String country;
    private String city;
    private String wikipediaLink;
    private String currency;
    private String officialLanguage;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<TravelerDTO> travelers;
    private List<TravelGroupDTO> groups;
}
