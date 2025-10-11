package com.travelmanager.repository;

import com.travelmanager.entity.ExpenseSplit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExpenseSplitRepository extends JpaRepository<ExpenseSplit, Long> {
    @Query("SELECT es FROM ExpenseSplit es WHERE es.deleted = false")
    List<ExpenseSplit> findAll();
    
    @Query("SELECT es FROM ExpenseSplit es WHERE es.id = :id AND es.deleted = false")
    Optional<ExpenseSplit> findById(Long id);
    
    @Query("SELECT es FROM ExpenseSplit es WHERE es.expense.id = :expenseId AND es.deleted = false")
    List<ExpenseSplit> findByExpenseId(Long expenseId);
    
    @Query("SELECT es FROM ExpenseSplit es WHERE es.traveler.id = :travelerId AND es.deleted = false")
    List<ExpenseSplit> findByTravelerId(Long travelerId);
}
