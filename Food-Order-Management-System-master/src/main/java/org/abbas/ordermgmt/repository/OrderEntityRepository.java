package org.abbas.ordermgmt.repository;

import org.abbas.ordermgmt.model.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderEntityRepository extends JpaRepository<OrderEntity, Long> {
    Optional<OrderEntity> findByOrderNumber(String orderNumber);
    List<OrderEntity> findByCustomerId(Long customerId);
    List<OrderEntity> findByStatus(OrderEntity.OrderStatus status);
    List<OrderEntity> findByOrderType(OrderEntity.OrderType orderType);
    List<OrderEntity> findByOrderTimeBetween(LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT o FROM OrderEntity o WHERE o.status = :status ORDER BY o.orderTime DESC")
    List<OrderEntity> findByStatusOrderByOrderTimeDesc(OrderEntity.OrderStatus status);
    
    @Query("SELECT o FROM OrderEntity o WHERE o.customer.id = :customerId ORDER BY o.orderTime DESC")
    List<OrderEntity> findByCustomerIdOrderByOrderTimeDesc(Long customerId);
}
