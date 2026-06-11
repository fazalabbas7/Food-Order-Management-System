package org.abbas.ordermgmt.controller;

import jakarta.validation.Valid;
import org.abbas.ordermgmt.dto.ApiResponse;
import org.abbas.ordermgmt.dto.AuthResponse;
import org.abbas.ordermgmt.dto.ForgotPasswordRequest;
import org.abbas.ordermgmt.dto.LoginRequest;
import org.abbas.ordermgmt.dto.PatchRequest;
import org.abbas.ordermgmt.dto.RegisterRequest;
import org.abbas.ordermgmt.dto.ResetPasswordRequest;
import org.abbas.ordermgmt.dto.UpdateRequest;
import org.abbas.ordermgmt.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest loginRequest) {
        logger.debug("Login request received: {}", loginRequest);
        AuthResponse authResponse = authService.login(loginRequest);
        return ResponseEntity.ok(ApiResponse.success("Login successful", authResponse));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest registerRequest) {
        AuthResponse authResponse = authService.register(registerRequest);
        return new ResponseEntity<>(ApiResponse.success("Registration successful", authResponse), HttpStatus.CREATED);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request.getEmail());
        return ResponseEntity.ok(ApiResponse.success("Password reset link sent to your email", null));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request.getToken(), request.getPassword(), request.getConfirmPassword());
        return ResponseEntity.ok(ApiResponse.success("Password reset successfully", null));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        authService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully", null));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<ApiResponse<org.abbas.ordermgmt.model.User>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRequest updateRequest) {
        org.abbas.ordermgmt.model.User user = authService.updateUser(id, updateRequest);
        return ResponseEntity.ok(ApiResponse.success("User updated successfully", user));
    }

    @PatchMapping("/users/{id}")
    public ResponseEntity<ApiResponse<org.abbas.ordermgmt.model.User>> patchUser(
            @PathVariable Long id,
            @RequestBody PatchRequest patchRequest) {
        org.abbas.ordermgmt.model.User user = authService.patchUser(id, patchRequest);
        return ResponseEntity.ok(ApiResponse.success("User patched successfully", user));
    }

    // Removed the redundant registerAdmin endpoint.
    // The /register endpoint now handles both ADMIN and CUSTOMER roles based on the RegisterRequest.role field.

    @DeleteMapping("/admins/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAdmin(@PathVariable Long id) {
        authService.deleteAdmin(id);
        return ResponseEntity.ok(ApiResponse.success("Admin deleted successfully", null));
    }
}