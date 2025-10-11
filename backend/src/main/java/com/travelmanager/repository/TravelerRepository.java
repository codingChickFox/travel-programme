package com.travelmanager.repository;

import com.travelmanager.entity.Traveler;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TravelerRepository extends JpaRepository<Traveler, Long> {
    @Query("SELECT t FROM Traveler t WHERE t.deleted = false")
    List<Traveler> findAll();
    
    @Query("SELECT t FROM Traveler t WHERE t.id = :id AND t.deleted = false")
    Optional<Traveler> findById(Long id);
    
    @Query("SELECT t FROM Traveler t WHERE t.travel.id = :travelId AND t.deleted = false")
    List<Traveler> findByTravelId(Long travelId);
}
