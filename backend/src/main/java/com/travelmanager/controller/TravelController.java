package com.travelmanager.controller;

import com.travelmanager.dto.TravelDTO;
import com.travelmanager.service.TravelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/travels")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TravelController {
    
    private final TravelService travelService;
    
    @GetMapping
    public ResponseEntity<List<TravelDTO>> getAllTravels(@RequestParam(required = false) Long groupId) {
        if (groupId != null) {
            return ResponseEntity.ok(travelService.getTravelsByGroupId(groupId));
        }
        return ResponseEntity.ok(travelService.getAllTravels());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<TravelDTO> getTravelById(@PathVariable Long id) {
        return ResponseEntity.ok(travelService.getTravelById(id));
    }
    
    @PostMapping
    public ResponseEntity<TravelDTO> createTravel(@RequestBody TravelDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(travelService.createTravel(dto));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<TravelDTO> updateTravel(@PathVariable Long id, @RequestBody TravelDTO dto) {
        return ResponseEntity.ok(travelService.updateTravel(id, dto));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTravel(@PathVariable Long id) {
        travelService.deleteTravel(id);
        return ResponseEntity.noContent().build();
    }
}
