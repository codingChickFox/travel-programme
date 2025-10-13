package com.travelmanager.controller;

import com.travelmanager.dto.TravelDTO;
import com.travelmanager.dto.TravelDetailDTO;
import com.travelmanager.service.TravelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/travels")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Travels", description = "Operations related to travels management")
public class TravelController {
    
    private final TravelService travelService;
    
    @Operation(summary = "Get all travels", description = "Retrieve a list of all travels")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list of travels")
    })
    @GetMapping
    public ResponseEntity<List<TravelDTO>> getAllTravels() {
        return ResponseEntity.ok(travelService.getAllTravels());
    }
    
    @Operation(summary = "Get travel by ID", description = "Retrieve a specific travel by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved travel"),
            @ApiResponse(responseCode = "404", description = "Travel not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<TravelDTO> getTravelById(
            @Parameter(description = "ID of the travel to retrieve") @PathVariable Long id) {
        return ResponseEntity.ok(travelService.getTravelById(id));
    }
    
    @Operation(summary = "Create a new travel", description = "Create a new travel with the provided details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Travel created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PostMapping
    public ResponseEntity<TravelDTO> createTravel(
            @Parameter(description = "Travel details") @Valid @RequestBody TravelDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(travelService.createTravel(dto));
    }
    
    @Operation(summary = "Update a travel", description = "Update an existing travel with the provided details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Travel updated successfully"),
            @ApiResponse(responseCode = "404", description = "Travel not found"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PutMapping("/{id}")
    public ResponseEntity<TravelDTO> updateTravel(
            @Parameter(description = "ID of the travel to update") @PathVariable Long id,
            @Parameter(description = "Updated travel details") @Valid @RequestBody TravelDTO dto) {
        return ResponseEntity.ok(travelService.updateTravel(id, dto));
    }
    
    @Operation(summary = "Delete a travel", description = "Delete a travel by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Travel deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Travel not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTravel(
            @Parameter(description = "ID of the travel to delete") @PathVariable Long id) {
        travelService.deleteTravel(id);
        return ResponseEntity.noContent().build();
    }
    
    @Operation(summary = "Get travel detail", description = "Retrieve detailed information about a travel including all travelers and groups")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved travel detail"),
            @ApiResponse(responseCode = "404", description = "Travel not found")
    })
    @GetMapping("/{id}/detail")
    public ResponseEntity<TravelDetailDTO> getTravelDetail(
            @Parameter(description = "ID of the travel to retrieve") @PathVariable Long id) {
        return ResponseEntity.ok(travelService.getTravelDetail(id));
    }
}
