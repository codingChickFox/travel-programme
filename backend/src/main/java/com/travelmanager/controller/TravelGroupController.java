package com.travelmanager.controller;

import com.travelmanager.dto.TravelGroupDTO;
import com.travelmanager.service.TravelGroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/travel-groups")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TravelGroupController {
    
    private final TravelGroupService travelGroupService;
    
    @GetMapping
    public ResponseEntity<List<TravelGroupDTO>> getAllTravelGroups() {
        return ResponseEntity.ok(travelGroupService.getAllTravelGroups());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<TravelGroupDTO> getTravelGroupById(@PathVariable Long id) {
        return ResponseEntity.ok(travelGroupService.getTravelGroupById(id));
    }
    
    @PostMapping
    public ResponseEntity<TravelGroupDTO> createTravelGroup(@RequestBody TravelGroupDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(travelGroupService.createTravelGroup(dto));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<TravelGroupDTO> updateTravelGroup(@PathVariable Long id, @RequestBody TravelGroupDTO dto) {
        return ResponseEntity.ok(travelGroupService.updateTravelGroup(id, dto));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTravelGroup(@PathVariable Long id) {
        travelGroupService.deleteTravelGroup(id);
        return ResponseEntity.noContent().build();
    }
}
