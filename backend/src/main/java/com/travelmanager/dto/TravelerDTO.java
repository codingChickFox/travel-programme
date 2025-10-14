package com.travelmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TravelerDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private LocalDate dateOfBirth;
    private String passportNumber;
    private LocalDate passportExpiry;
    private String idCardNumber;
    private LocalDate idCardExpiry;
    private String drivingLicenseNumber;
    private LocalDate drivingLicenseExpiry;
    private Long travelId;
    private Long userId;
    private Set<Long> groupIds;
}
