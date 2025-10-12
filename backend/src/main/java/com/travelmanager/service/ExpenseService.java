package com.travelmanager.service;

import com.travelmanager.dto.ExpenseDTO;
import com.travelmanager.dto.ExpenseSplitDTO;
import com.travelmanager.entity.Expense;
import com.travelmanager.entity.ExpenseSplit;
import com.travelmanager.entity.Travel;
import com.travelmanager.entity.Traveler;
import com.travelmanager.exception.ResourceNotFoundException;
import com.travelmanager.repository.ExpenseRepository;
import com.travelmanager.repository.ExpenseSplitRepository;
import com.travelmanager.repository.TravelRepository;
import com.travelmanager.repository.TravelerRepository;
import com.travelmanager.security.AuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExpenseService {
    
    private final ExpenseRepository expenseRepository;
    private final ExpenseSplitRepository expenseSplitRepository;
    private final TravelRepository travelRepository;
    private final TravelerRepository travelerRepository;
    private final AuthorizationService authorizationService;
    
    @Transactional(readOnly = true)
    public List<ExpenseDTO> getAllExpenses() {
        return expenseRepository.findAll().stream()
                .filter(authorizationService::canViewExpense)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public ExpenseDTO getExpenseById(Long id) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
        
        if (!authorizationService.canViewExpense(expense)) {
            throw new AccessDeniedException("You don't have permission to view this expense");
        }
        
        return convertToDTO(expense);
    }
    
    @Transactional(readOnly = true)
    public List<ExpenseDTO> getExpensesByTravelId(Long travelId) {
        return expenseRepository.findByTravelId(travelId).stream()
                .filter(authorizationService::canViewExpense)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public ExpenseDTO createExpense(ExpenseDTO dto) {
        Travel travel = travelRepository.findById(dto.getTravelId())
                .orElseThrow(() -> new ResourceNotFoundException("Travel not found"));
        
        Expense expense = new Expense();
        expense.setDescription(dto.getDescription());
        expense.setAmount(dto.getAmount());
        expense.setCategory(dto.getCategory());
        expense.setExpenseDate(dto.getExpenseDate());
        expense.setTravel(travel);
        
        return convertToDTO(expenseRepository.save(expense));
    }
    
    @Transactional
    public ExpenseDTO updateExpense(Long id, ExpenseDTO dto) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
        
        expense.setDescription(dto.getDescription());
        expense.setAmount(dto.getAmount());
        expense.setCategory(dto.getCategory());
        expense.setExpenseDate(dto.getExpenseDate());
        
        return convertToDTO(expenseRepository.save(expense));
    }
    
    @Transactional
    public void deleteExpense(Long id) {
        if (!authorizationService.canDelete()) {
            throw new AccessDeniedException("Only admins can delete expenses");
        }
        
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
        expense.setDeleted(true);
        expense.setDeletedAt(java.time.LocalDateTime.now());
        expenseRepository.save(expense);
    }
    
    @Transactional
    public ExpenseSplitDTO addExpenseSplit(ExpenseSplitDTO dto) {
        Expense expense = expenseRepository.findById(dto.getExpenseId())
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
        Traveler traveler = travelerRepository.findById(dto.getTravelerId())
                .orElseThrow(() -> new ResourceNotFoundException("Traveler not found"));
        
        ExpenseSplit split = new ExpenseSplit();
        split.setExpense(expense);
        split.setTraveler(traveler);
        split.setAmount(dto.getAmount());
        
        ExpenseSplit saved = expenseSplitRepository.save(split);
        return convertSplitToDTO(saved);
    }
    
    @Transactional(readOnly = true)
    public List<ExpenseSplitDTO> getExpenseSplitsByExpenseId(Long expenseId) {
        return expenseSplitRepository.findByExpenseId(expenseId).stream()
                .map(this::convertSplitToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ExpenseSplitDTO> getExpenseSplitsByTravelerId(Long travelerId) {
        return expenseSplitRepository.findByTravelerId(travelerId).stream()
                .map(this::convertSplitToDTO)
                .collect(Collectors.toList());
    }
    
    private ExpenseDTO convertToDTO(Expense expense) {
        return new ExpenseDTO(
                expense.getId(),
                expense.getDescription(),
                expense.getAmount(),
                expense.getCategory(),
                expense.getExpenseDate(),
                expense.getTravel().getId()
        );
    }
    
    private ExpenseSplitDTO convertSplitToDTO(ExpenseSplit split) {
        return new ExpenseSplitDTO(
                split.getId(),
                split.getExpense().getId(),
                split.getTraveler().getId(),
                split.getAmount()
        );
    }
}
