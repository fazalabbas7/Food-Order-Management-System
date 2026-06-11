package org.abbas.ordermgmt.service;

import org.abbas.ordermgmt.dto.PaymentDTO;
import org.abbas.ordermgmt.exception.ResourceNotFoundException;
import org.abbas.ordermgmt.model.OrderEntity;
import org.abbas.ordermgmt.model.Payment;
import org.abbas.ordermgmt.repository.OrderEntityRepository;
import org.abbas.ordermgmt.repository.PaymentRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal; // Import BigDecimal

@Service
@Transactional
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private OrderEntityRepository orderRepository;

    @Autowired
    private ModelMapper modelMapper;

    public PaymentDTO createPayment(PaymentDTO paymentDTO) {
        OrderEntity order = orderRepository.findById(paymentDTO.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + paymentDTO.getOrderId()));

        if (order.getPayment() != null) {
            throw new RuntimeException("Payment already exists for this order");
        }

        Payment payment = new Payment();
        payment.setOrder(order);
        // Convert Double from DTO to BigDecimal for the entity
        payment.setAmount(BigDecimal.valueOf(paymentDTO.getAmount()));
        payment.setPaymentMethod(paymentDTO.getPaymentMethod());
        payment.setCardLastFourDigits(paymentDTO.getCardLastFourDigits());
        payment.setStatus(Payment.PaymentStatus.PENDING);

        Payment savedPayment = paymentRepository.save(payment);
        return convertToDTO(savedPayment);
    }

    public PaymentDTO getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));
        return convertToDTO(payment);
    }

    public PaymentDTO getPaymentByOrderId(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for order id: " + orderId));
        return convertToDTO(payment);
    }

    public PaymentDTO processPayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));

        payment.setStatus(Payment.PaymentStatus.COMPLETED);
        payment.setTransactionId("TXN-" + System.currentTimeMillis());

        Payment updatedPayment = paymentRepository.save(payment);

        OrderEntity order = payment.getOrder();
        order.setStatus(OrderEntity.OrderStatus.COMPLETED);
        orderRepository.save(order);

        return convertToDTO(updatedPayment);
    }

    public PaymentDTO refundPayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));

        if (payment.getStatus() != Payment.PaymentStatus.COMPLETED) {
            throw new RuntimeException("Can only refund completed payments");
        }

        payment.setStatus(Payment.PaymentStatus.REFUNDED);
        Payment updatedPayment = paymentRepository.save(payment);
        return convertToDTO(updatedPayment);
    }

    private PaymentDTO convertToDTO(Payment payment) {
        PaymentDTO dto = modelMapper.map(payment, PaymentDTO.class);
        dto.setOrderNumber(payment.getOrder().getOrderNumber());
        return dto;
    }
}
