package org.abbas.ordermgmt.repository;

import org.abbas.ordermgmt.model.TableEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TableRepository extends JpaRepository<TableEntity, Long> {
    Optional<TableEntity> findByTableNumber(String tableNumber);
    List<TableEntity> findByAvailableTrue();
    List<TableEntity> findByCapacityGreaterThanEqual(Integer capacity);
    boolean existsByTableNumber(String tableNumber);
}
