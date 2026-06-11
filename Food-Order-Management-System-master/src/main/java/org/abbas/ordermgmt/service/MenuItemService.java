package org.abbas.ordermgmt.service;

import org.abbas.ordermgmt.dto.MenuItemDTO;
import org.abbas.ordermgmt.exception.ResourceNotFoundException;
import org.abbas.ordermgmt.model.Category;
import org.abbas.ordermgmt.model.MenuItem;
import org.abbas.ordermgmt.repository.CategoryRepository;
import org.abbas.ordermgmt.repository.MenuItemRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class MenuItemService {

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ModelMapper modelMapper;

    public MenuItemDTO createMenuItem(MenuItemDTO menuItemDTO) {
        if (menuItemRepository.existsByName(menuItemDTO.getName())) {
            throw new RuntimeException("Menu item with this name already exists");
        }

        Category category = categoryRepository.findById(menuItemDTO.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + menuItemDTO.getCategoryId()));

        MenuItem menuItem = modelMapper.map(menuItemDTO, MenuItem.class);
        menuItem.setCategory(category);
        menuItem.setAvailable(true);
        MenuItem savedMenuItem = menuItemRepository.save(menuItem);
        return modelMapper.map(savedMenuItem, MenuItemDTO.class);
    }

    public MenuItemDTO getMenuItemById(Long id) {
        MenuItem menuItem = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + id));
        return modelMapper.map(menuItem, MenuItemDTO.class);
    }

    public List<MenuItemDTO> getAllMenuItems() {
        return menuItemRepository.findAll().stream()
                .map(menuItem -> {
                    MenuItemDTO dto = modelMapper.map(menuItem, MenuItemDTO.class);
                    dto.setCategoryName(menuItem.getCategory().getName());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public List<MenuItemDTO> getAvailableMenuItems() {
        return menuItemRepository.findByAvailableTrue().stream()
                .map(menuItem -> {
                    MenuItemDTO dto = modelMapper.map(menuItem, MenuItemDTO.class);
                    dto.setCategoryName(menuItem.getCategory().getName());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public List<MenuItemDTO> getMenuItemsByCategory(Long categoryId) {
        return menuItemRepository.findByCategoryId(categoryId).stream()
                .map(menuItem -> {
                    MenuItemDTO dto = modelMapper.map(menuItem, MenuItemDTO.class);
                    dto.setCategoryName(menuItem.getCategory().getName());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public List<MenuItemDTO> getAvailableMenuItemsByCategory(Long categoryId) {
        return menuItemRepository.findByCategoryIdAndAvailableTrue(categoryId).stream()
                .map(menuItem -> {
                    MenuItemDTO dto = modelMapper.map(menuItem, MenuItemDTO.class);
                    dto.setCategoryName(menuItem.getCategory().getName());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public MenuItemDTO updateMenuItem(Long id, MenuItemDTO menuItemDTO) {
        MenuItem menuItem = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + id));

        if (!menuItem.getName().equals(menuItemDTO.getName()) && menuItemRepository.existsByName(menuItemDTO.getName())) {
            throw new RuntimeException("Menu item with this name already exists");
        }

        Category category = categoryRepository.findById(menuItemDTO.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + menuItemDTO.getCategoryId()));

        menuItem.setName(menuItemDTO.getName());
        menuItem.setDescription(menuItemDTO.getDescription());
        menuItem.setPrice(BigDecimal.valueOf(menuItemDTO.getPrice()));
        menuItem.setAvailable(menuItemDTO.getAvailable());
        menuItem.setImageUrl(menuItemDTO.getImageUrl());
        menuItem.setPreparationTime(menuItemDTO.getPreparationTime());
        menuItem.setCategory(category);

        MenuItem updatedMenuItem = menuItemRepository.save(menuItem);
        return modelMapper.map(updatedMenuItem, MenuItemDTO.class);
    }

    public void deleteMenuItem(Long id) {
        MenuItem menuItem = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + id));
        menuItemRepository.delete(menuItem);
    }

    public MenuItemDTO toggleAvailability(Long id) {
        MenuItem menuItem = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + id));
        menuItem.setAvailable(!menuItem.getAvailable());
        MenuItem updatedMenuItem = menuItemRepository.save(menuItem);
        return modelMapper.map(updatedMenuItem, MenuItemDTO.class);
    }
}
