package com.travelmanager.controller;

import com.travelmanager.dto.TravelerDTO;
import com.travelmanager.service.TravelerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/travelers")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Travelers", description = "Operations related to travelers management")
public class TravelerController {
    
    private final TravelerService travelerService;
    
    @Operation(summary = "Get all travelers", description = "Retrieve a list of all travelers, optionally filtered by travel ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list of travelers")
    })
    @GetMapping
    public ResponseEntity<List<TravelerDTO>> getAllTravelers(
            @Parameter(description = "Optional travel ID to filter travelers") @RequestParam(required = false) Long travelId) {
        if (travelId != null) {
            return ResponseEntity.ok(travelerService.getTravelersByTravelId(travelId));
        }
        return ResponseEntity.ok(travelerService.getAllTravelers());
    }
    
    @Operation(summary = "Get traveler by ID", description = "Retrieve a specific traveler by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved traveler"),
            @ApiResponse(responseCode = "404", description = "Traveler not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<TravelerDTO> getTravelerById(
            @Parameter(description = "ID of the traveler to retrieve") @PathVariable Long id) {
        return ResponseEntity.ok(travelerService.getTravelerById(id));
    }
    
    @Operation(summary = "Create a new traveler", description = "Create a new traveler with the provided details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Traveler created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PostMapping
    public ResponseEntity<TravelerDTO> createTraveler(
            @Parameter(description = "Traveler details") @RequestBody TravelerDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(travelerService.createTraveler(dto));
    }
    
    @Operation(summary = "Update a traveler", description = "Update an existing traveler with the provided details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Traveler updated successfully"),
            @ApiResponse(responseCode = "404", description = "Traveler not found"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PutMapping("/{id}")
    public ResponseEntity<TravelerDTO> updateTraveler(
            @Parameter(description = "ID of the traveler to update") @PathVariable Long id,
            @Parameter(description = "Updated traveler details") @RequestBody TravelerDTO dto) {
        return ResponseEntity.ok(travelerService.updateTraveler(id, dto));
    }
    
    @Operation(summary = "Delete a traveler", description = "Delete a traveler by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Traveler deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Traveler not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTraveler(
            @Parameter(description = "ID of the traveler to delete") @PathVariable Long id) {
        travelerService.deleteTraveler(id);
        return ResponseEntity.noContent().build();
    }
}
