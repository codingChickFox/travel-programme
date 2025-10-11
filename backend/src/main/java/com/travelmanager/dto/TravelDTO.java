package com.travelmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TravelDTO {
    private Long id;
    private String name;
    private String destination;
    private String country;
    private String city;
    private String wikipediaLink;
    private String currency;
    private String officialLanguage;
    private LocalDate startDate;
    private LocalDate endDate;
    private String description;
    private Long travelGroupId;
}
