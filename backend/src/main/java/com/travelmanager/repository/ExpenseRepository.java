package com.travelmanager.repository;

import com.travelmanager.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    @Query("SELECT e FROM Expense e WHERE e.deleted = false")
    List<Expense> findAll();
    
    @Query("SELECT e FROM Expense e WHERE e.id = :id AND e.deleted = false")
    Optional<Expense> findById(Long id);
    
    @Query("SELECT e FROM Expense e WHERE e.travel.id = :travelId AND e.deleted = false")
    List<Expense> findByTravelId(Long travelId);
}
