package org.abbas.ordermgmt.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.abbas.ordermgmt.model.OrderEntity;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {
    private Long id;
    private Long customerId;
    private String customerName; // This is derived, not directly set from frontend
    private Long tableId;
    private String tableNumber; // This is derived, not directly set from frontend
    private String orderNumber;
    private OrderEntity.OrderStatus status;
    private OrderEntity.OrderType orderType;
    private Double totalAmount;
    private Double taxAmount;
    private Double discountAmount;
    private Double finalAmount;
    private String specialInstructions;
    private LocalDateTime orderTime;

    // Customer contact details for delivery/takeout (can be overridden by user)
    private String customerFullName;
    private String customerEmail;
    private String customerPhoneNumber;

    // Delivery specific fields
    private DeliveryAddressDTO deliveryAddress;
    private LocalDateTime estimatedDeliveryTime;
    private LocalDateTime actualDeliveryTime;

    // Takeout specific fields
    private String pickupLocation;
    private LocalDateTime estimatedPickupTime;

    // Dine-in specific fields
    private ReservationDTO reservation;

    private List<OrderItemDTO> orderItems;
    private PaymentDTO payment;
}