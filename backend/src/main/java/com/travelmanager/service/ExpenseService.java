package com.travelmanager.service;

import com.travelmanager.dto.ExpenseDTO;
import com.travelmanager.dto.ExpenseSplitDTO;
import com.travelmanager.dto.FlightCostDTO;
import com.travelmanager.entity.Expense;
import com.travelmanager.entity.ExpenseSplit;
import com.travelmanager.entity.Travel;
import com.travelmanager.entity.TravelGroup;
import com.travelmanager.entity.Traveler;
import com.travelmanager.exception.ResourceNotFoundException;
import com.travelmanager.mapper.ExpenseMapper;
import com.travelmanager.mapper.ExpenseSplitMapper;
import com.travelmanager.repository.ExpenseRepository;
import com.travelmanager.repository.ExpenseSplitRepository;
import com.travelmanager.repository.TravelGroupRepository;
import com.travelmanager.repository.TravelRepository;
import com.travelmanager.repository.TravelerRepository;
import com.travelmanager.security.AuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExpenseService {
    
    private final ExpenseRepository expenseRepository;
    private final ExpenseSplitRepository expenseSplitRepository;
    private final TravelRepository travelRepository;
    private final TravelGroupRepository travelGroupRepository;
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
        expense.setBookingReference(dto.getBookingReference());
        expense.setFlightCompany(dto.getFlightCompany());
        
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
    
    @Transactional
    public FlightCostDTO createFlightCost(FlightCostDTO dto) {
        Travel travel = travelRepository.findById(dto.getTravelId())
                .orElseThrow(() -> new ResourceNotFoundException("Travel not found"));
        
        // Create the expense
        Expense expense = new Expense();
        expense.setDescription("Flight - " + (dto.getFlightCompany() != null ? dto.getFlightCompany() : ""));
        expense.setAmount(dto.getTotalAmount());
        expense.setCategory("FLIGHT");
        expense.setExpenseDate(dto.getExpenseDate());
        expense.setBookingReference(dto.getBookingReference());
        expense.setFlightCompany(dto.getFlightCompany());
        expense.setTravel(travel);
        
        // Set travel group if provided
        if (dto.getTravelGroupId() != null) {
            TravelGroup travelGroup = travelGroupRepository.findById(dto.getTravelGroupId())
                    .orElseThrow(() -> new ResourceNotFoundException("Travel group not found"));
            expense.setTravelGroup(travelGroup);
        }
        
        Expense savedExpense = expenseRepository.save(expense);
        
        // Create expense splits
        List<FlightCostDTO.TravelerSplitDTO> splits = createExpenseSplits(savedExpense, dto);
        
        // Build and return the response
        FlightCostDTO result = new FlightCostDTO();
        result.setId(savedExpense.getId());
        result.setBookingReference(savedExpense.getBookingReference());
        result.setFlightCompany(savedExpense.getFlightCompany());
        result.setTotalAmount(savedExpense.getAmount());
        result.setExpenseDate(savedExpense.getExpenseDate());
        result.setTravelId(savedExpense.getTravel().getId());
        result.setTravelGroupId(savedExpense.getTravelGroup() != null ? savedExpense.getTravelGroup().getId() : null);
        result.setTravelerSplits(splits);
        
        return result;
    }
    
    @Transactional
    public FlightCostDTO updateFlightCostSplits(Long expenseId, FlightCostDTO dto) {
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
        
        // Update expense details if provided
        if (dto.getTotalAmount() != null) {
            expense.setAmount(dto.getTotalAmount());
        }
        if (dto.getBookingReference() != null) {
            expense.setBookingReference(dto.getBookingReference());
        }
        if (dto.getFlightCompany() != null) {
            expense.setFlightCompany(dto.getFlightCompany());
        }
        
        expenseRepository.save(expense);
        
        // Update the splits based on manual overrides
        updateExpenseSplitsWithOverrides(expense, dto.getTravelerSplits());
        
        // Return updated flight cost
        return getFlightCost(expenseId);
    }
    
    @Transactional(readOnly = true)
    public FlightCostDTO getFlightCost(Long expenseId) {
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
        
        List<ExpenseSplit> splits = expenseSplitRepository.findByExpenseId(expenseId);
        
        FlightCostDTO result = new FlightCostDTO();
        result.setId(expense.getId());
        result.setBookingReference(expense.getBookingReference());
        result.setFlightCompany(expense.getFlightCompany());
        result.setTotalAmount(expense.getAmount());
        result.setExpenseDate(expense.getExpenseDate());
        result.setTravelId(expense.getTravel().getId());
        result.setTravelGroupId(expense.getTravelGroup() != null ? expense.getTravelGroup().getId() : null);
        
        List<FlightCostDTO.TravelerSplitDTO> travelerSplits = splits.stream()
                .map(split -> new FlightCostDTO.TravelerSplitDTO(
                        split.getTraveler().getId(),
                        split.getAmount(),
                        split.getManualOverride()
                ))
                .collect(Collectors.toList());
        result.setTravelerSplits(travelerSplits);
        
        return result;
    }
    
    private List<FlightCostDTO.TravelerSplitDTO> createExpenseSplits(Expense expense, FlightCostDTO dto) {
        Set<Long> travelerIds = new HashSet<>();
        
        // Collect traveler IDs from travel group if specified
        if (dto.getTravelGroupId() != null) {
            TravelGroup group = travelGroupRepository.findById(dto.getTravelGroupId())
                    .orElseThrow(() -> new ResourceNotFoundException("Travel group not found"));
            travelerIds.addAll(group.getTravelers().stream()
                    .map(Traveler::getId)
                    .collect(Collectors.toSet()));
        }
        
        // Add individual traveler IDs if specified
        if (dto.getTravelerIds() != null) {
            travelerIds.addAll(dto.getTravelerIds());
        }
        
        // If traveler splits are provided with amounts, use them
        if (dto.getTravelerSplits() != null && !dto.getTravelerSplits().isEmpty()) {
            return createSplitsFromProvided(expense, dto.getTravelerSplits());
        }
        
        // Otherwise, split evenly among all travelers
        return splitEvenly(expense, new ArrayList<>(travelerIds));
    }
    
    private List<FlightCostDTO.TravelerSplitDTO> createSplitsFromProvided(
            Expense expense, List<FlightCostDTO.TravelerSplitDTO> providedSplits) {
        List<FlightCostDTO.TravelerSplitDTO> result = new ArrayList<>();
        
        for (FlightCostDTO.TravelerSplitDTO splitDto : providedSplits) {
            Traveler traveler = travelerRepository.findById(splitDto.getTravelerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Traveler not found: " + splitDto.getTravelerId()));
            
            ExpenseSplit split = new ExpenseSplit();
            split.setExpense(expense);
            split.setTraveler(traveler);
            split.setAmount(splitDto.getAmount());
            split.setManualOverride(splitDto.getManualOverride() != null ? splitDto.getManualOverride() : false);
            
            expenseSplitRepository.save(split);
            result.add(new FlightCostDTO.TravelerSplitDTO(
                    traveler.getId(),
                    split.getAmount(),
                    split.getManualOverride()
            ));
        }
        
        return result;
    }
    
    private List<FlightCostDTO.TravelerSplitDTO> splitEvenly(Expense expense, List<Long> travelerIds) {
        if (travelerIds.isEmpty()) {
            throw new IllegalArgumentException("No travelers specified for expense split");
        }
        
        BigDecimal totalAmount = expense.getAmount();
        int travelerCount = travelerIds.size();
        BigDecimal splitAmount = totalAmount.divide(BigDecimal.valueOf(travelerCount), 2, RoundingMode.HALF_UP);
        
        // Calculate remainder to distribute
        BigDecimal totalSplit = splitAmount.multiply(BigDecimal.valueOf(travelerCount));
        BigDecimal remainder = totalAmount.subtract(totalSplit);
        
        List<FlightCostDTO.TravelerSplitDTO> result = new ArrayList<>();
        
        for (int i = 0; i < travelerIds.size(); i++) {
            Long travelerId = travelerIds.get(i);
            Traveler traveler = travelerRepository.findById(travelerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Traveler not found: " + travelerId));
            
            BigDecimal amount = splitAmount;
            // Add remainder to the first traveler
            if (i == 0) {
                amount = amount.add(remainder);
            }
            
            ExpenseSplit split = new ExpenseSplit();
            split.setExpense(expense);
            split.setTraveler(traveler);
            split.setAmount(amount);
            split.setManualOverride(false);
            
            expenseSplitRepository.save(split);
            result.add(new FlightCostDTO.TravelerSplitDTO(travelerId, amount, false));
        }
        
        return result;
    }
    
    private void updateExpenseSplitsWithOverrides(Expense expense, List<FlightCostDTO.TravelerSplitDTO> updates) {
        if (updates == null || updates.isEmpty()) {
            return;
        }
        
        List<ExpenseSplit> existingSplits = expenseSplitRepository.findByExpenseId(expense.getId());
        
        // Track manually overridden splits
        BigDecimal totalManualOverride = BigDecimal.ZERO;
        List<ExpenseSplit> autoAdjustSplits = new ArrayList<>();
        
        // Update splits with new values
        for (FlightCostDTO.TravelerSplitDTO updateDto : updates) {
            ExpenseSplit split = existingSplits.stream()
                    .filter(s -> s.getTraveler().getId().equals(updateDto.getTravelerId()))
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException("Expense split not found for traveler: " + updateDto.getTravelerId()));
            
            split.setAmount(updateDto.getAmount());
            split.setManualOverride(updateDto.getManualOverride() != null ? updateDto.getManualOverride() : false);
            
            if (split.getManualOverride()) {
                totalManualOverride = totalManualOverride.add(split.getAmount());
            } else {
                autoAdjustSplits.add(split);
            }
            
            expenseSplitRepository.save(split);
        }
        
        // Auto-adjust non-overridden splits
        if (!autoAdjustSplits.isEmpty()) {
            BigDecimal remainingAmount = expense.getAmount().subtract(totalManualOverride);
            BigDecimal splitAmount = remainingAmount.divide(
                    BigDecimal.valueOf(autoAdjustSplits.size()), 2, RoundingMode.HALF_UP);
            
            BigDecimal totalAutoSplit = splitAmount.multiply(BigDecimal.valueOf(autoAdjustSplits.size()));
            BigDecimal remainder = remainingAmount.subtract(totalAutoSplit);
            
            for (int i = 0; i < autoAdjustSplits.size(); i++) {
                ExpenseSplit split = autoAdjustSplits.get(i);
                BigDecimal amount = splitAmount;
                // Add remainder to the first auto-adjust split
                if (i == 0) {
                    amount = amount.add(remainder);
                }
                split.setAmount(amount);
                expenseSplitRepository.save(split);
            }
        }
    }
}
