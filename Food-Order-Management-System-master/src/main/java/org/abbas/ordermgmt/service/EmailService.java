package org.abbas.ordermgmt.service;

import jakarta.mail.internet.MimeMessage;
import org.abbas.ordermgmt.model.OrderEntity;
import org.abbas.ordermgmt.model.Reservation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public void sendPasswordResetEmail(String toEmail, String token, String username) {
        try {
            String resetUrl = frontendUrl + "/reset-password?token=" + token;
            
            Context context = new Context();
            context.setVariable("username", username);
            context.setVariable("resetUrl", resetUrl);
            context.setVariable("frontendUrl", frontendUrl);

            String htmlContent = templateEngine.process("email/password-reset", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Reset Your Password - Food Order Management");
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send password reset email", e);
        }
    }

    public void sendOrderConfirmationEmail(String toEmail, OrderEntity order, String customerName) {
        try {
            Context context = new Context();
            context.setVariable("customerName", customerName);
            context.setVariable("order", order);
            context.setVariable("frontendUrl", frontendUrl);

            String htmlContent = templateEngine.process("email/order-confirmation", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Order Confirmation #" + order.getOrderNumber());
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send order confirmation email", e);
        }
    }

    public void sendReservationConfirmationEmail(String toEmail, Reservation reservation, String customerName) {
        try {
            Context context = new Context();
            context.setVariable("reservationName", customerName);
            context.setVariable("reservationId", reservation.getId());
            context.setVariable("reservationDate", java.time.format.DateTimeFormatter.ofPattern("MMMM dd, yyyy 'at' h:mm a").format(reservation.getReservationTime()));
            context.setVariable("numberOfGuests", reservation.getNumberOfGuests());
            context.setVariable("tableNumber", reservation.getTable().getTableNumber());
            context.setVariable("reservationPhone", reservation.getReservationPhoneNumber());
            context.setVariable("reservationEmail", reservation.getReservationEmail());
            context.setVariable("specialRequests", reservation.getSpecialRequests() != null ? reservation.getSpecialRequests() : "");
            context.setVariable("status", reservation.getStatus().name());
            context.setVariable("frontendUrl", frontendUrl);

            String htmlContent = templateEngine.process("email/reservation-confirmation", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Reservation Confirmed - Table #" + reservation.getTable().getTableNumber());
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send reservation confirmation email", e);
        }
    }
}
