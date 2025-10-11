package com.travelmanager.repository;

import com.travelmanager.entity.Traveler;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TravelerRepository extends JpaRepository<Traveler, Long> {
    List<Traveler> findByTravelId(Long travelId);
}
