package com.travelmanager.service;

import com.travelmanager.dto.ExpenseDTO;
import com.travelmanager.dto.ExpenseSplitDTO;
import com.travelmanager.entity.Expense;
import com.travelmanager.entity.ExpenseSplit;
import com.travelmanager.entity.Travel;
import com.travelmanager.entity.Traveler;
import com.travelmanager.exception.ResourceNotFoundException;
import com.travelmanager.mapper.ExpenseMapper;
import com.travelmanager.mapper.ExpenseSplitMapper;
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
    private final ExpenseMapper expenseMapper;
    private final ExpenseSplitMapper expenseSplitMapper;
    
    @Transactional(readOnly = true)
    public List<ExpenseDTO> getAllExpenses() {
        return expenseRepository.findAll().stream()
                .filter(authorizationService::canViewExpense)
                .map(expenseMapper::toDto)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public ExpenseDTO getExpenseById(Long id) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
        
        if (!authorizationService.canViewExpense(expense)) {
            throw new AccessDeniedException("You don't have permission to view this expense");
        }
        
        return expenseMapper.toDto(expense);
    }
    
    @Transactional(readOnly = true)
    public List<ExpenseDTO> getExpensesByTravelId(Long travelId) {
        return expenseRepository.findByTravelId(travelId).stream()
                .filter(authorizationService::canViewExpense)
                .map(expenseMapper::toDto)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public ExpenseDTO createExpense(ExpenseDTO dto) {
        Travel travel = travelRepository.findById(dto.getTravelId())
                .orElseThrow(() -> new ResourceNotFoundException("Travel not found"));
        
        Expense expense = expenseMapper.toEntity(dto);
        expense.setTravel(travel);
        
        return expenseMapper.toDto(expenseRepository.save(expense));
    }
    
    @Transactional
    public ExpenseDTO updateExpense(Long id, ExpenseDTO dto) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
        
        expense.setDescription(dto.getDescription());
        expense.setAmount(dto.getAmount());
        expense.setCategory(dto.getCategory());
        expense.setExpenseDate(dto.getExpenseDate());
        
        return expenseMapper.toDto(expenseRepository.save(expense));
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
        
        ExpenseSplit split = expenseSplitMapper.toEntity(dto);
        split.setExpense(expense);
        split.setTraveler(traveler);
        
        ExpenseSplit saved = expenseSplitRepository.save(split);
        return expenseSplitMapper.toDto(saved);
    }
    
    @Transactional(readOnly = true)
    public List<ExpenseSplitDTO> getExpenseSplitsByExpenseId(Long expenseId) {
        return expenseSplitRepository.findByExpenseId(expenseId).stream()
                .map(expenseSplitMapper::toDto)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ExpenseSplitDTO> getExpenseSplitsByTravelerId(Long travelerId) {
        return expenseSplitRepository.findByTravelerId(travelerId).stream()
                .map(expenseSplitMapper::toDto)
                .collect(Collectors.toList());
    }
}
