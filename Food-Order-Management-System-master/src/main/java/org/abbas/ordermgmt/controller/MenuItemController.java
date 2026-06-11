package org.abbas.ordermgmt.controller;

import jakarta.validation.Valid;
import org.abbas.ordermgmt.dto.ApiResponse;
import org.abbas.ordermgmt.dto.MenuItemDTO;
import org.abbas.ordermgmt.service.MenuItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu-items")
@CrossOrigin(origins = "*")
public class MenuItemController {

    @Autowired
    private MenuItemService menuItemService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MenuItemDTO>> createMenuItem(@Valid @RequestBody MenuItemDTO menuItemDTO) {
        MenuItemDTO createdMenuItem = menuItemService.createMenuItem(menuItemDTO);
        return new ResponseEntity<>(ApiResponse.success("Menu item created successfully", createdMenuItem), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MenuItemDTO>> getMenuItemById(@PathVariable Long id) {
        MenuItemDTO menuItem = menuItemService.getMenuItemById(id);
        return ResponseEntity.ok(ApiResponse.success(menuItem));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MenuItemDTO>>> getAllMenuItems() {
        List<MenuItemDTO> menuItems = menuItemService.getAllMenuItems();
        return ResponseEntity.ok(ApiResponse.success(menuItems));
    }

    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<MenuItemDTO>>> getAvailableMenuItems() {
        List<MenuItemDTO> menuItems = menuItemService.getAvailableMenuItems();
        return ResponseEntity.ok(ApiResponse.success(menuItems));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse<List<MenuItemDTO>>> getMenuItemsByCategory(@PathVariable Long categoryId) {
        List<MenuItemDTO> menuItems = menuItemService.getMenuItemsByCategory(categoryId);
        return ResponseEntity.ok(ApiResponse.success(menuItems));
    }

    @GetMapping("/category/{categoryId}/available")
    public ResponseEntity<ApiResponse<List<MenuItemDTO>>> getAvailableMenuItemsByCategory(@PathVariable Long categoryId) {
        List<MenuItemDTO> menuItems = menuItemService.getAvailableMenuItemsByCategory(categoryId);
        return ResponseEntity.ok(ApiResponse.success(menuItems));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MenuItemDTO>> updateMenuItem(@PathVariable Long id, @Valid @RequestBody MenuItemDTO menuItemDTO) {
        MenuItemDTO updatedMenuItem = menuItemService.updateMenuItem(id, menuItemDTO);
        return ResponseEntity.ok(ApiResponse.success("Menu item updated successfully", updatedMenuItem));
    }

    @PatchMapping("/{id}/availability")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MenuItemDTO>> toggleAvailability(@PathVariable Long id) {
        MenuItemDTO menuItem = menuItemService.toggleAvailability(id);
        return ResponseEntity.ok(ApiResponse.success("Menu item availability toggled successfully", menuItem));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteMenuItem(@PathVariable Long id) {
        menuItemService.deleteMenuItem(id);
        return ResponseEntity.ok(ApiResponse.success("Menu item deleted successfully", null));
    }
}
