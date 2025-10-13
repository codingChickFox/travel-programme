package com.travelmanager.controller;

import com.travelmanager.dto.TravelGroupDTO;
import com.travelmanager.service.TravelGroupService;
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
@RequestMapping("/travel-groups")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Travel Groups", description = "Operations related to travel groups management")
public class TravelGroupController {
    
    private final TravelGroupService travelGroupService;
    
    @Operation(summary = "Get all travel groups", description = "Retrieve a list of all travel groups")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list of travel groups")
    })
    @GetMapping
    public ResponseEntity<List<TravelGroupDTO>> getAllTravelGroups() {
        return ResponseEntity.ok(travelGroupService.getAllTravelGroups());
    }
    
    @Operation(summary = "Get travel group by ID", description = "Retrieve a specific travel group by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved travel group"),
            @ApiResponse(responseCode = "404", description = "Travel group not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<TravelGroupDTO> getTravelGroupById(
            @Parameter(description = "ID of the travel group to retrieve") @PathVariable Long id) {
        return ResponseEntity.ok(travelGroupService.getTravelGroupById(id));
    }
    
    @Operation(summary = "Create a new travel group", description = "Create a new travel group with the provided details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Travel group created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PostMapping
    public ResponseEntity<TravelGroupDTO> createTravelGroup(
            @Parameter(description = "Travel group details") @RequestBody TravelGroupDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(travelGroupService.createTravelGroup(dto));
    }
    
    @Operation(summary = "Update a travel group", description = "Update an existing travel group with the provided details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Travel group updated successfully"),
            @ApiResponse(responseCode = "404", description = "Travel group not found"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PutMapping("/{id}")
    public ResponseEntity<TravelGroupDTO> updateTravelGroup(
            @Parameter(description = "ID of the travel group to update") @PathVariable Long id,
            @Parameter(description = "Updated travel group details") @RequestBody TravelGroupDTO dto) {
        return ResponseEntity.ok(travelGroupService.updateTravelGroup(id, dto));
    }
    
    @Operation(summary = "Delete a travel group", description = "Delete a travel group by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Travel group deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Travel group not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTravelGroup(
            @Parameter(description = "ID of the travel group to delete") @PathVariable Long id) {
        travelGroupService.deleteTravelGroup(id);
        return ResponseEntity.noContent().build();
    }
    
    @Operation(summary = "Add traveler to group", description = "Add a traveler to a travel group")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Traveler added to group successfully"),
            @ApiResponse(responseCode = "404", description = "Travel group or traveler not found"),
            @ApiResponse(responseCode = "400", description = "Traveler already in group")
    })
    @PostMapping("/{groupId}/travelers/{travelerId}")
    public ResponseEntity<TravelGroupDTO> addTravelerToGroup(
            @Parameter(description = "ID of the travel group") @PathVariable Long groupId,
            @Parameter(description = "ID of the traveler to add") @PathVariable Long travelerId) {
        return ResponseEntity.ok(travelGroupService.addTravelerToGroup(groupId, travelerId));
    }
    
    @Operation(summary = "Remove traveler from group", description = "Remove a traveler from a travel group")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Traveler removed from group successfully"),
            @ApiResponse(responseCode = "404", description = "Travel group or traveler not found")
    })
    @DeleteMapping("/{groupId}/travelers/{travelerId}")
    public ResponseEntity<TravelGroupDTO> removeTravelerFromGroup(
            @Parameter(description = "ID of the travel group") @PathVariable Long groupId,
            @Parameter(description = "ID of the traveler to remove") @PathVariable Long travelerId) {
        return ResponseEntity.ok(travelGroupService.removeTravelerFromGroup(groupId, travelerId));
    }
}
