package com.travelmanager.repository;

import com.travelmanager.entity.Travel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TravelRepository extends JpaRepository<Travel, Long> {
    @Query("SELECT t FROM Travel t WHERE t.deleted = false")
    List<Travel> findAll();
    
    @Query("SELECT t FROM Travel t WHERE t.id = :id AND t.deleted = false")
    Optional<Travel> findById(Long id);
    
    @Query("SELECT t FROM Travel t WHERE t.travelGroup.id = :travelGroupId AND t.deleted = false")
    List<Travel> findByTravelGroupId(Long travelGroupId);
}
