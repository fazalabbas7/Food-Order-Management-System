package org.abbas.ordermgmt.service;

import org.abbas.ordermgmt.dto.TableDTO;
import org.abbas.ordermgmt.exception.ResourceNotFoundException;
import org.abbas.ordermgmt.model.TableEntity;
import org.abbas.ordermgmt.repository.TableRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TableService {

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private ModelMapper modelMapper;

    public TableDTO createTable(TableDTO tableDTO) {
        if (tableRepository.existsByTableNumber(tableDTO.getTableNumber())) {
            throw new RuntimeException("Table with this number already exists");
        }

        TableEntity table = modelMapper.map(tableDTO, TableEntity.class);
        table.setAvailable(true);
        TableEntity savedTable = tableRepository.save(table);
        return modelMapper.map(savedTable, TableDTO.class);
    }

    public TableDTO getTableById(Long id) {
        TableEntity table = tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with id: " + id));
        return modelMapper.map(table, TableDTO.class);
    }

    public TableDTO getTableByNumber(String tableNumber) {
        TableEntity table = tableRepository.findByTableNumber(tableNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with number: " + tableNumber));
        return modelMapper.map(table, TableDTO.class);
    }

    public List<TableDTO> getAllTables() {
        return tableRepository.findAll().stream()
                .map(table -> modelMapper.map(table, TableDTO.class))
                .collect(Collectors.toList());
    }

    public List<TableDTO> getAvailableTables() {
        return tableRepository.findByAvailableTrue().stream()
                .map(table -> modelMapper.map(table, TableDTO.class))
                .collect(Collectors.toList());
    }

    public List<TableDTO> getTablesByCapacity(Integer minCapacity) {
        return tableRepository.findByCapacityGreaterThanEqual(minCapacity).stream()
                .map(table -> modelMapper.map(table, TableDTO.class))
                .collect(Collectors.toList());
    }

    public TableDTO updateTable(Long id, TableDTO tableDTO) {
        TableEntity table = tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with id: " + id));

        if (!table.getTableNumber().equals(tableDTO.getTableNumber()) && tableRepository.existsByTableNumber(tableDTO.getTableNumber())) {
            throw new RuntimeException("Table with this number already exists");
        }

        table.setTableNumber(tableDTO.getTableNumber());
        table.setCapacity(tableDTO.getCapacity());
        table.setAvailable(tableDTO.getAvailable());
        table.setLocation(tableDTO.getLocation());

        TableEntity updatedTable = tableRepository.save(table);
        return modelMapper.map(updatedTable, TableDTO.class);
    }

    public void deleteTable(Long id) {
        TableEntity table = tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with id: " + id));
        tableRepository.delete(table);
    }

    public TableDTO toggleAvailability(Long id) {
        TableEntity table = tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with id: " + id));
        table.setAvailable(!table.getAvailable());
        TableEntity updatedTable = tableRepository.save(table);
        return modelMapper.map(updatedTable, TableDTO.class);
    }
}
