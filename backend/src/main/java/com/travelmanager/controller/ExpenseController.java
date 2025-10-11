package com.travelmanager.controller;

import com.travelmanager.dto.ExpenseDTO;
import com.travelmanager.dto.ExpenseSplitDTO;
import com.travelmanager.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/expenses")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ExpenseController {
    
    private final ExpenseService expenseService;
    
    @GetMapping
    public ResponseEntity<List<ExpenseDTO>> getAllExpenses(@RequestParam(required = false) Long travelId) {
        if (travelId != null) {
            return ResponseEntity.ok(expenseService.getExpensesByTravelId(travelId));
        }
        return ResponseEntity.ok(expenseService.getAllExpenses());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ExpenseDTO> getExpenseById(@PathVariable Long id) {
        return ResponseEntity.ok(expenseService.getExpenseById(id));
    }
    
    @PostMapping
    public ResponseEntity<ExpenseDTO> createExpense(@RequestBody ExpenseDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(expenseService.createExpense(dto));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ExpenseDTO> updateExpense(@PathVariable Long id, @RequestBody ExpenseDTO dto) {
        return ResponseEntity.ok(expenseService.updateExpense(id, dto));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long id) {
        expenseService.deleteExpense(id);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/splits")
    public ResponseEntity<ExpenseSplitDTO> addExpenseSplit(@RequestBody ExpenseSplitDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(expenseService.addExpenseSplit(dto));
    }
    
    @GetMapping("/{expenseId}/splits")
    public ResponseEntity<List<ExpenseSplitDTO>> getExpenseSplits(@PathVariable Long expenseId) {
        return ResponseEntity.ok(expenseService.getExpenseSplitsByExpenseId(expenseId));
    }
    
    @GetMapping("/splits/traveler/{travelerId}")
    public ResponseEntity<List<ExpenseSplitDTO>> getTravelerExpenseSplits(@PathVariable Long travelerId) {
        return ResponseEntity.ok(expenseService.getExpenseSplitsByTravelerId(travelerId));
    }
}
