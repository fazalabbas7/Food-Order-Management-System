package org.abbas.ordermgmt.controller;

import jakarta.validation.Valid;
import org.abbas.ordermgmt.dto.ApiResponse;
import org.abbas.ordermgmt.dto.ReservationDTO;
import org.abbas.ordermgmt.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@CrossOrigin(origins = "*")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @PostMapping
    public ResponseEntity<ApiResponse<ReservationDTO>> createReservation(@Valid @RequestBody ReservationDTO reservationDTO) {
        ReservationDTO createdReservation = reservationService.createReservation(reservationDTO);
        return new ResponseEntity<>(ApiResponse.success("Reservation created successfully", createdReservation), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ReservationDTO>> getReservationById(@PathVariable Long id) {
        ReservationDTO reservation = reservationService.getReservationById(id);
        return ResponseEntity.ok(ApiResponse.success(reservation));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ReservationDTO>>> getAllReservations() {
        List<ReservationDTO> reservations = reservationService.getAllReservations();
        return ResponseEntity.ok(ApiResponse.success(reservations));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<ReservationDTO>>> getReservationsByCustomer(@PathVariable Long customerId) {
        List<ReservationDTO> reservations = reservationService.getReservationsByCustomer(customerId);
        return ResponseEntity.ok(ApiResponse.success(reservations));
    }

    @GetMapping("/table/{tableId}")
    public ResponseEntity<ApiResponse<List<ReservationDTO>>> getReservationsByTable(@PathVariable Long tableId) {
        List<ReservationDTO> reservations = reservationService.getReservationsByTable(tableId);
        return ResponseEntity.ok(ApiResponse.success(reservations));
    }

    @GetMapping("/customer/{customerId}/upcoming")
    public ResponseEntity<ApiResponse<List<ReservationDTO>>> getUpcomingReservationsByCustomer(@PathVariable Long customerId) {
        List<ReservationDTO> reservations = reservationService.getUpcomingReservationsByCustomer(customerId);
        return ResponseEntity.ok(ApiResponse.success(reservations));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ReservationDTO>> updateReservation(@PathVariable Long id, @Valid @RequestBody ReservationDTO reservationDTO) {
        ReservationDTO updatedReservation = reservationService.updateReservation(id, reservationDTO);
        return ResponseEntity.ok(ApiResponse.success("Reservation updated successfully", updatedReservation));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<ReservationDTO>> cancelReservation(@PathVariable Long id) {
        ReservationDTO reservation = reservationService.cancelReservation(id);
        return ResponseEntity.ok(ApiResponse.success("Reservation cancelled successfully", reservation));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteReservation(@PathVariable Long id) {
        reservationService.deleteReservation(id);
        return ResponseEntity.ok(ApiResponse.success("Reservation deleted successfully", null));
    }
}
