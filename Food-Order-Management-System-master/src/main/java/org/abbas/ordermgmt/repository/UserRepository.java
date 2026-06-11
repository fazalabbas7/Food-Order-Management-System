package org.abbas.ordermgmt.repository;

import org.abbas.ordermgmt.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // Optional<User> findByUsername(String username); // Removed
    Optional<User> findByEmail(String email);
    // boolean existsByUsername(String username); // Removed
    boolean existsByEmail(String email);
}