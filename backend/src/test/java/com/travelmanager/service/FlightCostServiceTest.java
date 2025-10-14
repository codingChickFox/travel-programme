package com.travelmanager.service;

import com.travelmanager.dto.FlightCostDTO;
import com.travelmanager.entity.*;
import com.travelmanager.exception.ResourceNotFoundException;
import com.travelmanager.repository.*;
import com.travelmanager.security.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for FlightCost functionality in ExpenseService.
 */
@ExtendWith(MockitoExtension.class)
class FlightCostServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;
    
    @Mock
    private ExpenseSplitRepository expenseSplitRepository;
    
    @Mock
    private TravelRepository travelRepository;
    
    @Mock
    private TravelGroupRepository travelGroupRepository;
    
    @Mock
    private TravelerRepository travelerRepository;
    
    @Mock
    private AuthorizationService authorizationService;
    
    @Mock
    private com.travelmanager.mapper.ExpenseMapper expenseMapper;
    
    @Mock
    private com.travelmanager.mapper.ExpenseSplitMapper expenseSplitMapper;

    @InjectMocks
    private ExpenseService expenseService;

    private Travel testTravel;
    private TravelGroup testGroup;
    private Traveler traveler1;
    private Traveler traveler2;
    private Traveler traveler3;

    @BeforeEach
    void setUp() {
        testTravel = new Travel();
        testTravel.setId(1L);
        testTravel.setName("Europe Trip");
        
        testGroup = new TravelGroup();
        testGroup.setId(1L);
        testGroup.setName("Family");
        
        traveler1 = new Traveler();
        traveler1.setId(1L);
        traveler1.setFirstName("John");
        traveler1.setLastName("Doe");
        
        traveler2 = new Traveler();
        traveler2.setId(2L);
        traveler2.setFirstName("Jane");
        traveler2.setLastName("Doe");
        
        traveler3 = new Traveler();
        traveler3.setId(3L);
        traveler3.setFirstName("Bob");
        traveler3.setLastName("Smith");
        
        Set<Traveler> groupTravelers = new HashSet<>();
        groupTravelers.add(traveler1);
        groupTravelers.add(traveler2);
        testGroup.setTravelers(groupTravelers);
    }

    @Test
    void testCreateFlightCostWithEvenSplit() {
        // Given
        FlightCostDTO dto = new FlightCostDTO();
        dto.setBookingReference("ABC123");
        dto.setFlightCompany("Air Travel");
        dto.setTotalAmount(new BigDecimal("300.00"));
        dto.setExpenseDate(LocalDate.now());
        dto.setTravelId(1L);
        dto.setTravelGroupId(1L);
        
        Expense savedExpense = new Expense();
        savedExpense.setId(1L);
        savedExpense.setAmount(new BigDecimal("300.00"));
        savedExpense.setBookingReference("ABC123");
        savedExpense.setFlightCompany("Air Travel");
        savedExpense.setTravel(testTravel);
        savedExpense.setTravelGroup(testGroup);
        
        when(travelRepository.findById(1L)).thenReturn(Optional.of(testTravel));
        when(travelGroupRepository.findById(1L)).thenReturn(Optional.of(testGroup));
        when(expenseRepository.save(any(Expense.class))).thenReturn(savedExpense);
        when(travelerRepository.findById(1L)).thenReturn(Optional.of(traveler1));
        when(travelerRepository.findById(2L)).thenReturn(Optional.of(traveler2));
        when(expenseSplitRepository.save(any(ExpenseSplit.class))).thenAnswer(i -> i.getArguments()[0]);
        
        // When
        FlightCostDTO result = expenseService.createFlightCost(dto);
        
        // Then
        assertNotNull(result);
        assertEquals("ABC123", result.getBookingReference());
        assertEquals("Air Travel", result.getFlightCompany());
        assertEquals(new BigDecimal("300.00"), result.getTotalAmount());
        assertEquals(2, result.getTravelerSplits().size());
        
        // Verify expense was saved
        verify(expenseRepository, times(1)).save(any(Expense.class));
        
        // Verify splits were created for each traveler
        verify(expenseSplitRepository, times(2)).save(any(ExpenseSplit.class));
    }

    @Test
    void testCreateFlightCostWithIndividualTravelers() {
        // Given
        FlightCostDTO dto = new FlightCostDTO();
        dto.setBookingReference("XYZ789");
        dto.setFlightCompany("Budget Airlines");
        dto.setTotalAmount(new BigDecimal("450.00"));
        dto.setExpenseDate(LocalDate.now());
        dto.setTravelId(1L);
        dto.setTravelerIds(Arrays.asList(1L, 2L, 3L));
        
        Expense savedExpense = new Expense();
        savedExpense.setId(2L);
        savedExpense.setAmount(new BigDecimal("450.00"));
        savedExpense.setBookingReference("XYZ789");
        savedExpense.setFlightCompany("Budget Airlines");
        savedExpense.setTravel(testTravel);
        
        when(travelRepository.findById(1L)).thenReturn(Optional.of(testTravel));
        when(expenseRepository.save(any(Expense.class))).thenReturn(savedExpense);
        when(travelerRepository.findById(1L)).thenReturn(Optional.of(traveler1));
        when(travelerRepository.findById(2L)).thenReturn(Optional.of(traveler2));
        when(travelerRepository.findById(3L)).thenReturn(Optional.of(traveler3));
        when(expenseSplitRepository.save(any(ExpenseSplit.class))).thenAnswer(i -> i.getArguments()[0]);
        
        // When
        FlightCostDTO result = expenseService.createFlightCost(dto);
        
        // Then
        assertNotNull(result);
        assertEquals(3, result.getTravelerSplits().size());
        
        // Each traveler should get 150.00
        BigDecimal expectedAmount = new BigDecimal("150.00");
        for (FlightCostDTO.TravelerSplitDTO split : result.getTravelerSplits()) {
            assertNotNull(split.getAmount());
            assertFalse(split.getManualOverride());
        }
        
        // Verify splits were created for each traveler
        verify(expenseSplitRepository, times(3)).save(any(ExpenseSplit.class));
    }

    @Test
    void testCreateFlightCostWithManualOverrides() {
        // Given
        List<FlightCostDTO.TravelerSplitDTO> splits = Arrays.asList(
            new FlightCostDTO.TravelerSplitDTO(1L, new BigDecimal("120.00"), true),
            new FlightCostDTO.TravelerSplitDTO(2L, new BigDecimal("180.00"), false)
        );
        
        FlightCostDTO dto = new FlightCostDTO();
        dto.setBookingReference("MAN123");
        dto.setFlightCompany("Premium Air");
        dto.setTotalAmount(new BigDecimal("300.00"));
        dto.setExpenseDate(LocalDate.now());
        dto.setTravelId(1L);
        dto.setTravelerSplits(splits);
        
        Expense savedExpense = new Expense();
        savedExpense.setId(3L);
        savedExpense.setAmount(new BigDecimal("300.00"));
        savedExpense.setBookingReference("MAN123");
        savedExpense.setFlightCompany("Premium Air");
        savedExpense.setTravel(testTravel);
        
        when(travelRepository.findById(1L)).thenReturn(Optional.of(testTravel));
        when(expenseRepository.save(any(Expense.class))).thenReturn(savedExpense);
        when(travelerRepository.findById(1L)).thenReturn(Optional.of(traveler1));
        when(travelerRepository.findById(2L)).thenReturn(Optional.of(traveler2));
        when(expenseSplitRepository.save(any(ExpenseSplit.class))).thenAnswer(i -> i.getArguments()[0]);
        
        // When
        FlightCostDTO result = expenseService.createFlightCost(dto);
        
        // Then
        assertNotNull(result);
        assertEquals(2, result.getTravelerSplits().size());
        
        // Verify manual override is respected
        Optional<FlightCostDTO.TravelerSplitDTO> manualSplit = result.getTravelerSplits().stream()
            .filter(s -> s.getTravelerId().equals(1L))
            .findFirst();
        assertTrue(manualSplit.isPresent());
        assertEquals(new BigDecimal("120.00"), manualSplit.get().getAmount());
        assertTrue(manualSplit.get().getManualOverride());
    }

    @Test
    void testCreateFlightCostWithInvalidTravel() {
        // Given
        FlightCostDTO dto = new FlightCostDTO();
        dto.setTravelId(999L);
        dto.setTotalAmount(new BigDecimal("300.00"));
        
        when(travelRepository.findById(999L)).thenReturn(Optional.empty());
        
        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            expenseService.createFlightCost(dto);
        });
    }

    @Test
    void testCreateFlightCostWithInvalidTravelGroup() {
        // Given
        FlightCostDTO dto = new FlightCostDTO();
        dto.setTravelId(1L);
        dto.setTravelGroupId(999L);
        dto.setTotalAmount(new BigDecimal("300.00"));
        
        when(travelRepository.findById(1L)).thenReturn(Optional.of(testTravel));
        when(travelGroupRepository.findById(999L)).thenReturn(Optional.empty());
        
        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            expenseService.createFlightCost(dto);
        });
    }
}
