package org.abbas.ordermgmt.service;

import org.abbas.ordermgmt.dto.AuthResponse;
import org.abbas.ordermgmt.dto.LoginRequest;
import org.abbas.ordermgmt.dto.PatchRequest;
import org.abbas.ordermgmt.dto.RegisterRequest;
import org.abbas.ordermgmt.dto.UpdateRequest;
import org.abbas.ordermgmt.model.Customer;
import org.abbas.ordermgmt.model.PasswordResetToken;
import org.abbas.ordermgmt.model.Role;
import org.abbas.ordermgmt.model.User;
import org.abbas.ordermgmt.repository.CustomerRepository;
import org.abbas.ordermgmt.repository.PasswordResetTokenRepository;
import org.abbas.ordermgmt.repository.UserRepository;
import org.abbas.ordermgmt.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // Import Transactional

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private CustomerRepository customerRepository;

    @Value("${app.password-reset.token.expiration-in-minutes}")
    private int tokenExpirationMinutes;

    public AuthResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = tokenProvider.generateToken(authentication);
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Long customerId = null;
        if (user.getRole() == Role.CUSTOMER) {
            Customer customer = customerRepository.findByUserEmail(user.getEmail())
                    .orElse(null);
            if (customer != null) {
                customerId = customer.getId();
            }
        }

        return new AuthResponse(
                token,
                "Bearer",
                user.getId(),
                user.getEmail(),
                user.getRole().name(),
                customerId
        );
    }

    public AuthResponse register(RegisterRequest registerRequest) {
        // Validate confirmPassword matches password
        if (registerRequest.getConfirmPassword() != null && 
            !registerRequest.getConfirmPassword().equals(registerRequest.getPassword())) {
            throw new RuntimeException("Passwords do not match");
        }

        User user = new User();
        user.setEmail(registerRequest.getEmail());
        user.setFullName(registerRequest.getFullName());
        user.setPhoneNumber(registerRequest.getPhoneNumber());
        user.setPassword(registerRequest.getPassword()); // Don't encode here, UserService will encode
        user.setAddress(registerRequest.getAddress());
        user.setRole(registerRequest.getRole() != null ? registerRequest.getRole() : Role.CUSTOMER); // Set role dynamically, default to CUSTOMER
        user.setActive(true);

        User savedUser = userService.createUser(user);

        Long customerId = null;
        // Create corresponding Customer record only if the role is CUSTOMER
        if (savedUser.getRole() == Role.CUSTOMER) {
            Customer customer = new Customer();
            customer.setUser(savedUser);
            customer.setCustomerDisplayName(registerRequest.getFullName());
            customer.setCustomerPhoneNumber(registerRequest.getPhoneNumber());
            customer.setCustomerAddress(registerRequest.getAddress());
            customer.setLoyaltyPoints(0);
            Customer savedCustomer = customerRepository.save(customer);
            customerId = savedCustomer.getId();
        }

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        registerRequest.getEmail(),
                        registerRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = tokenProvider.generateToken(authentication);

        return new AuthResponse(
                token,
                "Bearer",
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getRole().name(),
                customerId
        );
    }

    @Transactional // Added Transactional annotation
    public void forgotPassword(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        // Delete any existing tokens for this user to ensure only one is active
        passwordResetTokenRepository.deleteByUser(user);

        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(token);
        resetToken.setUser(user);
        resetToken.setExpiryDate(LocalDateTime.now().plusMinutes(tokenExpirationMinutes));
        passwordResetTokenRepository.save(resetToken);

        emailService.sendPasswordResetEmail(user.getEmail(), token, user.getFullName());
    }

    @Transactional // Added Transactional annotation
    public void resetPassword(String token, String newPassword, String confirmPassword) {
        if (!newPassword.equals(confirmPassword)) {
            throw new RuntimeException("Passwords do not match");
        }

        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid or expired token"));

        if (resetToken.isExpired()) {
            passwordResetTokenRepository.delete(resetToken);
            throw new RuntimeException("Token has expired");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        passwordResetTokenRepository.delete(resetToken);
    }

    public void deleteUser(Long id) {
        userService.deleteUser(id);
    }

    public User updateUser(Long id, UpdateRequest updateRequest) {
        User user = new User();
        user.setEmail(updateRequest.getEmail());
        user.setFullName(updateRequest.getFullName());
        user.setPhoneNumber(updateRequest.getPhoneNumber());
        user.setAddress(updateRequest.getAddress());
        if (updateRequest.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(updateRequest.getPassword()));
        }
        return userService.updateUser(id, user);
    }

    public User patchUser(Long id, PatchRequest patchRequest) {
        User user = new User();
        if (patchRequest.getEmail() != null) {
            user.setEmail(patchRequest.getEmail());
        }
        if (patchRequest.getFullName() != null) {
            user.setFullName(patchRequest.getFullName());
        }
        if (patchRequest.getPhoneNumber() != null) {
            user.setPhoneNumber(patchRequest.getPhoneNumber());
        }
        if (patchRequest.getAddress() != null) {
            user.setAddress(patchRequest.getAddress());
        }
        if (patchRequest.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(patchRequest.getPassword()));
        }
        if (patchRequest.getActive() != null) {
            user.setActive(patchRequest.getActive());
        }
        return userService.updateUser(id, user);
    }

    public void deleteAdmin(Long id) {
        User user = userService.getUserById(id);
        if (user.getRole() != Role.ADMIN) {
            throw new RuntimeException("User is not an admin");
        }
        userService.deleteUser(id);
    }
}