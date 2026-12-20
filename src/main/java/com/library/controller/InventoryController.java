package com.library.controller;

import com.library.dto.BookResponse;
import com.library.dto.InventorySummary;
import com.library.service.InventoryService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public InventorySummary summary() {
        return inventoryService.summary();
    }

    @GetMapping("/available")
    public List<BookResponse> available() {
        return inventoryService.availableBooks();
    }

    @GetMapping("/borrowed")
    public List<BookResponse> borrowed() {
        return inventoryService.borrowedBooks();
    }
}
