package com.travelmanager.controller;

import com.travelmanager.dto.TravelerDTO;
import com.travelmanager.service.TravelerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/travelers")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TravelerController {
    
    private final TravelerService travelerService;
    
    @GetMapping
    public ResponseEntity<List<TravelerDTO>> getAllTravelers(@RequestParam(required = false) Long travelId) {
        if (travelId != null) {
            return ResponseEntity.ok(travelerService.getTravelersByTravelId(travelId));
        }
        return ResponseEntity.ok(travelerService.getAllTravelers());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<TravelerDTO> getTravelerById(@PathVariable Long id) {
        return ResponseEntity.ok(travelerService.getTravelerById(id));
    }
    
    @PostMapping
    public ResponseEntity<TravelerDTO> createTraveler(@RequestBody TravelerDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(travelerService.createTraveler(dto));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<TravelerDTO> updateTraveler(@PathVariable Long id, @RequestBody TravelerDTO dto) {
        return ResponseEntity.ok(travelerService.updateTraveler(id, dto));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTraveler(@PathVariable Long id) {
        travelerService.deleteTraveler(id);
        return ResponseEntity.noContent().build();
    }
}
