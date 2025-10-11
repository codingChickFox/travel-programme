package com.travelmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Public DTO for Traveler that only exposes name.
 * Used when users view other travelers they don't own.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TravelerPublicDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private Long travelId;
}
