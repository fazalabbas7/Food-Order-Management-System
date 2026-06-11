package org.abbas.ordermgmt.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.abbas.ordermgmt.model.Reservation;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReservationDTO {
    private Long id;
    private Long customerId;
    private String customerName;
    private Long tableId;
    private String tableNumber;
    
    @NotNull(message = "Reservation time is required")
    private LocalDateTime reservationTime;
    
    @NotNull(message = "Number of guests is required")
    @Min(value = 1, message = "Number of guests must be at least 1")
    private Integer numberOfGuests;

    // New fields for dine-in reservation details
    private String reservationName;
    private String reservationPhoneNumber;
    private String reservationEmail;
    
    private Reservation.ReservationStatus status;
    private String specialRequests;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}