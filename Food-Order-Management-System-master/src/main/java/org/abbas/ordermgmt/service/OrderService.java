package org.abbas.ordermgmt.service;

import com.google.maps.errors.ApiException;
import com.google.maps.model.GeocodingResult;
import org.abbas.ordermgmt.dto.*;
import org.abbas.ordermgmt.exception.ResourceNotFoundException;
import org.abbas.ordermgmt.model.*;
import org.abbas.ordermgmt.repository.*;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderService {

    @Autowired
    private OrderEntityRepository orderRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private ReservationService reservationService; // Inject ReservationService

    @Autowired
    private GoogleMapsService googleMapsService; // Inject GoogleMapsService

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private EmailService emailService;

    public OrderDTO createOrder(OrderDTO orderDTO) {
        Customer customer = customerRepository.findById(orderDTO.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + orderDTO.getCustomerId()));

        OrderEntity order = new OrderEntity();
        order.setCustomer(customer);
        order.setOrderType(orderDTO.getOrderType());
        order.setStatus(OrderEntity.OrderStatus.PENDING);
        order.setSpecialInstructions(orderDTO.getSpecialInstructions());

        // Set customer contact details from DTO
        order.setCustomerFullName(orderDTO.getCustomerFullName());
        order.setCustomerEmail(orderDTO.getCustomerEmail());
        order.setCustomerPhoneNumber(orderDTO.getCustomerPhoneNumber());

        // Handle order type specific fields
        switch (orderDTO.getOrderType()) {
            case DELIVERY:
                if (orderDTO.getDeliveryAddress() == null) {
                    throw new IllegalArgumentException("Delivery address is required for DELIVERY order type.");
                }
                DeliveryAddress deliveryAddress = modelMapper.map(orderDTO.getDeliveryAddress(), DeliveryAddress.class);

                // Geocode the address
                String fullAddress = String.format("%s, %s, %s",
                        deliveryAddress.getStreet(), deliveryAddress.getCity(), deliveryAddress.getPostalCode());
                try {
                    GeocodingResult geocodingResult = googleMapsService.geocodeAddress(fullAddress);
                    if (geocodingResult != null && geocodingResult.geometry != null && geocodingResult.geometry.location != null) {
                        deliveryAddress.setLatitude(geocodingResult.geometry.location.lat);
                        deliveryAddress.setLongitude(geocodingResult.geometry.location.lng);
                    } else {
                        System.err.println("Geocoding failed for address: " + fullAddress);
                        // Optionally throw an exception or set default coordinates
                    }
                } catch (ApiException | InterruptedException | IOException e) {
                    System.err.println("Error during geocoding for address: " + fullAddress + " - " + e.getMessage());
                    // Optionally throw an exception or set default coordinates
                }

                order.setDeliveryAddress(deliveryAddress);
                order.setEstimatedDeliveryTime(orderDTO.getEstimatedDeliveryTime());
                break;
            case TAKEOUT:
                if (orderDTO.getPickupLocation() == null || orderDTO.getPickupLocation().isEmpty()) {
                    // Assuming a default pickup location if not provided, or throw error
                    // For now, let's assume it's optional or will be set by the system later
                }
                order.setPickupLocation(orderDTO.getPickupLocation());
                order.setEstimatedPickupTime(orderDTO.getEstimatedPickupTime());
                break;
            case DINE_IN:
                if (orderDTO.getReservation() == null) {
                    throw new IllegalArgumentException("Reservation details are required for DINE_IN order type.");
                }
                // Create a new reservation using the ReservationService
                ReservationDTO createdReservationDTO = reservationService.createReservation(orderDTO.getReservation());
                // Retrieve the managed Reservation entity using its ID
                Reservation managedReservation = reservationService.getReservationEntityById(createdReservationDTO.getId());
                order.setReservation(managedReservation);
                // Link table from reservation for convenience
                order.setTable(managedReservation.getTable());
                break;
            default:
                // Should not happen if OrderType is an enum and all cases are handled
                throw new IllegalArgumentException("Unknown order type: " + orderDTO.getOrderType());
        }

        OrderEntity savedOrder = orderRepository.save(order);

        if (orderDTO.getOrderItems() != null && !orderDTO.getOrderItems().isEmpty()) {
            for (OrderItemDTO itemDTO : orderDTO.getOrderItems()) {
                MenuItem menuItem = menuItemRepository.findById(itemDTO.getMenuItemId())
                        .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + itemDTO.getMenuItemId()));

                OrderItem orderItem = new OrderItem();
                orderItem.setOrder(savedOrder);
                orderItem.setMenuItem(menuItem);
                orderItem.setQuantity(itemDTO.getQuantity());
                orderItem.setUnitPrice(menuItem.getPrice());
                orderItem.setSpecialInstructions(itemDTO.getSpecialInstructions());
                orderItem.calculateTotal();

                savedOrder.getOrderItems().add(orderItem);
            }
            // Save order again after adding items and calculating totals
            calculateOrderTotals(savedOrder);
            savedOrder = orderRepository.save(savedOrder);
        }

        try {
            emailService.sendOrderConfirmationEmail(customer.getUser().getEmail(), savedOrder, customer.getUser().getFullName());
        } catch (Exception e) {
            System.err.println("Failed to send order confirmation email: " + e.getMessage());
        }

        return convertToDTO(savedOrder);
    }

    public OrderDTO getOrderById(Long id) {
        OrderEntity order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        return convertToDTO(order);
    }

    public OrderDTO getOrderByNumber(String orderNumber) {
        OrderEntity order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with number: " + orderNumber));
        return convertToDTO(order);
    }

    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<OrderDTO> getOrdersByCustomer(Long customerId) {
        return orderRepository.findByCustomerIdOrderByOrderTimeDesc(customerId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<OrderDTO> getOrdersByStatus(OrderEntity.OrderStatus status) {
        return orderRepository.findByStatusOrderByOrderTimeDesc(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public OrderDTO updateOrderStatus(Long id, OrderEntity.OrderStatus status) {
        OrderEntity order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        order.setStatus(status);

        if (status == OrderEntity.OrderStatus.COMPLETED) {
            order.setActualDeliveryTime(LocalDateTime.now());
        }

        OrderEntity updatedOrder = orderRepository.save(order);
        return convertToDTO(updatedOrder);
    }

    public OrderDTO addItemToOrder(Long orderId, OrderItemDTO itemDTO) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        if (order.getStatus() != OrderEntity.OrderStatus.PENDING) {
            throw new RuntimeException("Cannot add items to an order that is not in PENDING status");
        }

        MenuItem menuItem = menuItemRepository.findById(itemDTO.getMenuItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + itemDTO.getMenuItemId()));

        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(order);
        orderItem.setMenuItem(menuItem);
        orderItem.setQuantity(itemDTO.getQuantity());
        orderItem.setUnitPrice(menuItem.getPrice());
        orderItem.setSpecialInstructions(itemDTO.getSpecialInstructions());
        orderItem.calculateTotal();

        order.getOrderItems().add(orderItem);
        calculateOrderTotals(order);
        OrderEntity updatedOrder = orderRepository.save(order);
        return convertToDTO(updatedOrder);
    }

    public OrderDTO removeItemFromOrder(Long orderId, Long orderItemId) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        if (order.getStatus() != OrderEntity.OrderStatus.PENDING) {
            throw new RuntimeException("Cannot remove items from an order that is not in PENDING status");
        }

        OrderItem orderItem = orderItemRepository.findById(orderItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Order item not found with id: " + orderItemId));

        if (!orderItem.getOrder().getId().equals(orderId)) {
            throw new RuntimeException("Order item does not belong to this order");
        }

        order.getOrderItems().remove(orderItem);
        calculateOrderTotals(order);
        OrderEntity updatedOrder = orderRepository.save(order);
        return convertToDTO(updatedOrder);
    }

    public void deleteOrder(Long id) {
        OrderEntity order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        orderRepository.delete(order);
    }

    private void calculateOrderTotals(OrderEntity order) {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : order.getOrderItems()) {
            total = total.add(item.getTotalPrice());
        }
        order.setTotalAmount(total);
        order.setTaxAmount(total.multiply(BigDecimal.valueOf(0.10))); // 10% tax
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setFinalAmount(total.add(order.getTaxAmount()).subtract(order.getDiscountAmount()));
    }

    private OrderDTO convertToDTO(OrderEntity order) {
        OrderDTO dto = modelMapper.map(order, OrderDTO.class);
        dto.setCustomerName(order.getCustomer().getUser().getFullName());
        if (order.getTable() != null) {
            dto.setTableNumber(order.getTable().getTableNumber());
        }
        
        // Map customer contact details to DTO
        dto.setCustomerFullName(order.getCustomerFullName());
        dto.setCustomerEmail(order.getCustomerEmail());
        dto.setCustomerPhoneNumber(order.getCustomerPhoneNumber());

        // Map order type specific fields
        if (order.getOrderType() == OrderEntity.OrderType.DELIVERY && order.getDeliveryAddress() != null) {
            dto.setDeliveryAddress(modelMapper.map(order.getDeliveryAddress(), DeliveryAddressDTO.class));
        }
        
        if (order.getOrderType() == OrderEntity.OrderType.DINE_IN && order.getReservation() != null) {
            dto.setReservation(modelMapper.map(order.getReservation(), ReservationDTO.class));
        }

        dto.setOrderItems(order.getOrderItems().stream()
                .map(item -> {
                    OrderItemDTO itemDTO = modelMapper.map(item, OrderItemDTO.class);
                    itemDTO.setMenuItemName(item.getMenuItem().getName());
                    return itemDTO;
                })
                .collect(Collectors.toList()));
        if (order.getPayment() != null) {
            dto.setPayment(modelMapper.map(order.getPayment(), PaymentDTO.class));
        }
        return dto;
    }
}