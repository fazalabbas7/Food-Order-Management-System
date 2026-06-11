package org.abbas.ordermgmt.controller;

import jakarta.validation.Valid;
import org.abbas.ordermgmt.dto.ApiResponse;
import org.abbas.ordermgmt.dto.TableDTO;
import org.abbas.ordermgmt.service.TableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tables")
@CrossOrigin(origins = "*")
public class TableController {

    @Autowired
    private TableService tableService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<TableDTO>> createTable(@Valid @RequestBody TableDTO tableDTO) {
        TableDTO createdTable = tableService.createTable(tableDTO);
        return new ResponseEntity<>(ApiResponse.success("Table created successfully", createdTable), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TableDTO>> getTableById(@PathVariable Long id) {
        TableDTO table = tableService.getTableById(id);
        return ResponseEntity.ok(ApiResponse.success(table));
    }

    @GetMapping("/number/{tableNumber}")
    public ResponseEntity<ApiResponse<TableDTO>> getTableByNumber(@PathVariable String tableNumber) {
        TableDTO table = tableService.getTableByNumber(tableNumber);
        return ResponseEntity.ok(ApiResponse.success(table));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TableDTO>>> getAllTables() {
        List<TableDTO> tables = tableService.getAllTables();
        return ResponseEntity.ok(ApiResponse.success(tables));
    }

    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<TableDTO>>> getAvailableTables() {
        List<TableDTO> tables = tableService.getAvailableTables();
        return ResponseEntity.ok(ApiResponse.success(tables));
    }

    @GetMapping("/capacity/{minCapacity}")
    public ResponseEntity<ApiResponse<List<TableDTO>>> getTablesByCapacity(@PathVariable Integer minCapacity) {
        List<TableDTO> tables = tableService.getTablesByCapacity(minCapacity);
        return ResponseEntity.ok(ApiResponse.success(tables));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<TableDTO>> updateTable(@PathVariable Long id, @Valid @RequestBody TableDTO tableDTO) {
        TableDTO updatedTable = tableService.updateTable(id, tableDTO);
        return ResponseEntity.ok(ApiResponse.success("Table updated successfully", updatedTable));
    }

    @PatchMapping("/{id}/availability")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<TableDTO>> toggleAvailability(@PathVariable Long id) {
        TableDTO table = tableService.toggleAvailability(id);
        return ResponseEntity.ok(ApiResponse.success("Table availability toggled successfully", table));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteTable(@PathVariable Long id) {
        tableService.deleteTable(id);
        return ResponseEntity.ok(ApiResponse.success("Table deleted successfully", null));
    }
}
