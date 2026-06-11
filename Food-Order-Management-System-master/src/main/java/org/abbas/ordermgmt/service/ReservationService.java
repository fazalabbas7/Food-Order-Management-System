package org.abbas.ordermgmt.service;

import org.abbas.ordermgmt.dto.ReservationDTO;
import org.abbas.ordermgmt.exception.ResourceNotFoundException;
import org.abbas.ordermgmt.model.Customer;
import org.abbas.ordermgmt.model.Reservation;
import org.abbas.ordermgmt.model.TableEntity;
import org.abbas.ordermgmt.repository.CustomerRepository;
import org.abbas.ordermgmt.repository.ReservationRepository;
import org.abbas.ordermgmt.repository.TableRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private EmailService emailService;

    public ReservationDTO createReservation(ReservationDTO reservationDTO) {
        Customer customer = customerRepository.findById(reservationDTO.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + reservationDTO.getCustomerId()));

        TableEntity table = tableRepository.findById(reservationDTO.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with id: " + reservationDTO.getTableId()));

        if (table.getCapacity() < reservationDTO.getNumberOfGuests()) {
            throw new RuntimeException("Table capacity is insufficient for the number of guests");
        }

        LocalDateTime reservationTime = reservationDTO.getReservationTime();
        LocalDateTime startTime = reservationTime.minusHours(2);
        LocalDateTime endTime = reservationTime.plusHours(2);

        List<Reservation> conflictingReservations = reservationRepository.findConflictingReservations(
                reservationDTO.getTableId(), startTime, endTime);

        if (!conflictingReservations.isEmpty()) {
            throw new RuntimeException("Table is already reserved for this time slot");
        }

        Reservation reservation = modelMapper.map(reservationDTO, Reservation.class);
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setStatus(Reservation.ReservationStatus.CONFIRMED);

        // Update to use the User's details or customer-specific details
        if (reservation.getReservationName() == null || reservation.getReservationName().isEmpty()) {
            // Prioritize customerDisplayName if available, otherwise fallback to user's fullName
            reservation.setReservationName(customer.getCustomerDisplayName() != null && !customer.getCustomerDisplayName().isEmpty() ?
                                            customer.getCustomerDisplayName() : customer.getUser().getFullName());
        }
        if (reservation.getReservationPhoneNumber() == null || reservation.getReservationPhoneNumber().isEmpty()) {
            // Prioritize customerPhoneNumber if available, otherwise fallback to user's phoneNumber
            reservation.setReservationPhoneNumber(customer.getCustomerPhoneNumber() != null && !customer.getCustomerPhoneNumber().isEmpty() ?
                                                    customer.getCustomerPhoneNumber() : customer.getUser().getPhoneNumber());
        }
        if (reservation.getReservationEmail() == null || reservation.getReservationEmail().isEmpty()) {
            // Fallback to user's email
            reservation.setReservationEmail(customer.getUser().getEmail());
        }

        Reservation savedReservation = reservationRepository.save(reservation);

        try {
            emailService.sendReservationConfirmationEmail(
                savedReservation.getReservationEmail(),
                savedReservation,
                savedReservation.getReservationName()
            );
        } catch (Exception e) {
            System.err.println("Failed to send reservation confirmation email: " + e.getMessage());
        }

        return convertToDTO(savedReservation);
    }

    public ReservationDTO getReservationById(Long id) {
        Reservation reservation = getReservationEntityById(id); // Use the new helper method
        return convertToDTO(reservation);
    }

    public List<ReservationDTO> getAllReservations() {
        return reservationRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ReservationDTO> getReservationsByCustomer(Long customerId) {
        return reservationRepository.findByCustomerId(customerId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ReservationDTO> getReservationsByTable(Long tableId) {
        return reservationRepository.findByTableId(tableId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ReservationDTO> getUpcomingReservationsByCustomer(Long customerId) {
        return reservationRepository.findUpcomingReservationsByCustomer(customerId, LocalDateTime.now()).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public ReservationDTO updateReservation(Long id, ReservationDTO reservationDTO) {
        Reservation reservation = getReservationEntityById(id); // Use the new helper method

        if (reservationDTO.getReservationTime() != null) {
            LocalDateTime reservationTime = reservationDTO.getReservationTime();
            LocalDateTime startTime = reservationTime.minusHours(2);
            LocalDateTime endTime = reservationTime.plusHours(2);

            List<Reservation> conflictingReservations = reservationRepository.findConflictingReservations(
                    reservation.getTable().getId(), startTime, endTime);

            conflictingReservations.removeIf(r -> r.getId().equals(id));

            if (!conflictingReservations.isEmpty()) {
                throw new RuntimeException("Table is already reserved for this time slot");
            }

            reservation.setReservationTime(reservationTime);
        }

        if (reservationDTO.getNumberOfGuests() != null) {
            if (reservation.getTable().getCapacity() < reservationDTO.getNumberOfGuests()) {
                throw new RuntimeException("Table capacity is insufficient for the number of guests");
            }
            reservation.setNumberOfGuests(reservationDTO.getNumberOfGuests());
        }

        if (reservationDTO.getSpecialRequests() != null) {
            reservation.setSpecialRequests(reservationDTO.getSpecialRequests());
        }

        Reservation updatedReservation = reservationRepository.save(reservation);
        return convertToDTO(updatedReservation);
    }

    public ReservationDTO cancelReservation(Long id) {
        Reservation reservation = getReservationEntityById(id); // Use the new helper method

        reservation.setStatus(Reservation.ReservationStatus.CANCELLED);
        Reservation updatedReservation = reservationRepository.save(reservation);
        return convertToDTO(updatedReservation);
    }

    public void deleteReservation(Long id) {
        Reservation reservation = getReservationEntityById(id); // Use the new helper method
        reservationRepository.delete(reservation);
    }

    public Reservation getReservationEntityById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
    }

    private ReservationDTO convertToDTO(Reservation reservation) {
        ReservationDTO dto = modelMapper.map(reservation, ReservationDTO.class);
        // Update to use the User's fullName or customerDisplayName
        dto.setCustomerName(reservation.getCustomer().getCustomerDisplayName() != null && !reservation.getCustomer().getCustomerDisplayName().isEmpty() ?
                            reservation.getCustomer().getCustomerDisplayName() : reservation.getCustomer().getUser().getFullName());
        dto.setTableNumber(reservation.getTable().getTableNumber());
        return dto;
    }
}
