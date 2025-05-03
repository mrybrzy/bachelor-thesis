package com.iaib.tagarakendus.transaction;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Slf4j
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/transaction")
    public ResponseEntity<TransactionDto> createTransaction(@RequestBody TransactionDto transactionDto) {
        log.info("Creating transaction {}", transactionDto);
        return new ResponseEntity<>(transactionService.createTransaction(transactionDto), HttpStatus.CREATED);
    }

    @GetMapping("/transaction/{budget_id}")
    public ResponseEntity<List<TransactionDto>> getTransactionsByBudgetId(@PathVariable("budget_id") Long budgetId) {
        return new ResponseEntity<>(transactionService.getTransactionsByBudgetId(budgetId), HttpStatus.OK);
    }

    @DeleteMapping("transaction/{transaction_id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable("transaction_id") Long transactionId) {
        if (transactionService.deleteTransactionById(transactionId)) {
            return new ResponseEntity<>(HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}
