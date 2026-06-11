package org.abbas.ordermgmt.repository;

import org.abbas.ordermgmt.model.Customer;
import org.abbas.ordermgmt.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByUserEmail(String email);
    Optional<Customer> findByUser(User user);
    Optional<Customer> findByCustomerPhoneNumber(String phoneNumber);
    boolean existsByUserEmail(String email);
    boolean existsByCustomerPhoneNumber(String phoneNumber);
}
