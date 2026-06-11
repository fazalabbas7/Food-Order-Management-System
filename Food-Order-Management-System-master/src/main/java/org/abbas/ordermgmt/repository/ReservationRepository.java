package org.abbas.ordermgmt.repository;

import org.abbas.ordermgmt.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByCustomerId(Long customerId);
    List<Reservation> findByTableId(Long tableId);
    List<Reservation> findByStatus(Reservation.ReservationStatus status);
    
    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId AND r.reservationTime BETWEEN :start AND :end AND r.status != 'CANCELLED'")
    List<Reservation> findConflictingReservations(Long tableId, LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT r FROM Reservation r WHERE r.customer.id = :customerId AND r.reservationTime >= :now ORDER BY r.reservationTime")
    List<Reservation> findUpcomingReservationsByCustomer(Long customerId, LocalDateTime now);
}
