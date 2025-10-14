package com.travelmanager.controller;

import com.travelmanager.dto.ExpenseDTO;
import com.travelmanager.dto.ExpenseSplitDTO;
import com.travelmanager.dto.FlightCostDTO;
import com.travelmanager.service.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/expenses")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Expenses", description = "Operations related to expenses and expense splits management")
public class ExpenseController {
    
    private final ExpenseService expenseService;
    
    @Operation(summary = "Get all expenses", description = "Retrieve a list of all expenses, optionally filtered by travel ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list of expenses")
    })
    @GetMapping
    public ResponseEntity<List<ExpenseDTO>> getAllExpenses(
            @Parameter(description = "Optional travel ID to filter expenses") @RequestParam(required = false) Long travelId) {
        if (travelId != null) {
            return ResponseEntity.ok(expenseService.getExpensesByTravelId(travelId));
        }
        return ResponseEntity.ok(expenseService.getAllExpenses());
    }
    
    @Operation(summary = "Get expense by ID", description = "Retrieve a specific expense by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved expense"),
            @ApiResponse(responseCode = "404", description = "Expense not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ExpenseDTO> getExpenseById(
            @Parameter(description = "ID of the expense to retrieve") @PathVariable Long id) {
        return ResponseEntity.ok(expenseService.getExpenseById(id));
    }
    
    @Operation(summary = "Create a new expense", description = "Create a new expense with the provided details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Expense created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PostMapping
    public ResponseEntity<ExpenseDTO> createExpense(
            @Parameter(description = "Expense details") @RequestBody ExpenseDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(expenseService.createExpense(dto));
    }
    
    @Operation(summary = "Update an expense", description = "Update an existing expense with the provided details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Expense updated successfully"),
            @ApiResponse(responseCode = "404", description = "Expense not found"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ExpenseDTO> updateExpense(
            @Parameter(description = "ID of the expense to update") @PathVariable Long id,
            @Parameter(description = "Updated expense details") @RequestBody ExpenseDTO dto) {
        return ResponseEntity.ok(expenseService.updateExpense(id, dto));
    }
    
    @Operation(summary = "Delete an expense", description = "Delete an expense by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Expense deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Expense not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(
            @Parameter(description = "ID of the expense to delete") @PathVariable Long id) {
        expenseService.deleteExpense(id);
        return ResponseEntity.noContent().build();
    }
    
    @Operation(summary = "Add an expense split", description = "Create a new expense split for distributing expense among travelers")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Expense split created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PostMapping("/splits")
    public ResponseEntity<ExpenseSplitDTO> addExpenseSplit(
            @Parameter(description = "Expense split details") @RequestBody ExpenseSplitDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(expenseService.addExpenseSplit(dto));
    }
    
    @Operation(summary = "Get expense splits for an expense", description = "Retrieve all expense splits for a specific expense")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved expense splits")
    })
    @GetMapping("/{expenseId}/splits")
    public ResponseEntity<List<ExpenseSplitDTO>> getExpenseSplits(
            @Parameter(description = "ID of the expense to get splits for") @PathVariable Long expenseId) {
        return ResponseEntity.ok(expenseService.getExpenseSplitsByExpenseId(expenseId));
    }
    
    @Operation(summary = "Get expense splits for a traveler", description = "Retrieve all expense splits for a specific traveler")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved expense splits")
    })
    @GetMapping("/splits/traveler/{travelerId}")
    public ResponseEntity<List<ExpenseSplitDTO>> getTravelerExpenseSplits(
            @Parameter(description = "ID of the traveler to get splits for") @PathVariable Long travelerId) {
        return ResponseEntity.ok(expenseService.getExpenseSplitsByTravelerId(travelerId));
    }
    
    @Operation(summary = "Create a flight cost", description = "Create a flight expense with automatic split distribution among travelers or group members")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Flight cost created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PostMapping("/flight-costs")
    public ResponseEntity<FlightCostDTO> createFlightCost(
            @Parameter(description = "Flight cost details") @RequestBody FlightCostDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(expenseService.createFlightCost(dto));
    }
    
    @Operation(summary = "Update flight cost splits", description = "Update the cost splits for a flight expense, handling manual overrides and auto-adjustment")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Flight cost splits updated successfully"),
            @ApiResponse(responseCode = "404", description = "Flight cost not found")
    })
    @PutMapping("/flight-costs/{expenseId}/splits")
    public ResponseEntity<FlightCostDTO> updateFlightCostSplits(
            @Parameter(description = "ID of the expense to update") @PathVariable Long expenseId,
            @Parameter(description = "Updated split details") @RequestBody FlightCostDTO dto) {
        return ResponseEntity.ok(expenseService.updateFlightCostSplits(expenseId, dto));
    }
    
    @Operation(summary = "Get flight cost details", description = "Retrieve flight cost details including all splits")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved flight cost"),
            @ApiResponse(responseCode = "404", description = "Flight cost not found")
    })
    @GetMapping("/flight-costs/{expenseId}")
    public ResponseEntity<FlightCostDTO> getFlightCost(
            @Parameter(description = "ID of the expense to retrieve") @PathVariable Long expenseId) {
        return ResponseEntity.ok(expenseService.getFlightCost(expenseId));
    }
}
