package com.travelmanager.repository;

import com.travelmanager.entity.TravelGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TravelGroupRepository extends JpaRepository<TravelGroup, Long> {
    @Query("SELECT tg FROM TravelGroup tg WHERE tg.deleted = false")
    List<TravelGroup> findAll();
    
    @Query("SELECT tg FROM TravelGroup tg WHERE tg.id = :id AND tg.deleted = false")
    Optional<TravelGroup> findById(Long id);
}
