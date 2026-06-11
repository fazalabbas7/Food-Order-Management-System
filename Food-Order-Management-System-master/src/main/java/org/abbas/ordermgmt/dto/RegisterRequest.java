package org.abbas.ordermgmt.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.abbas.ordermgmt.model.Role; // Import Role enum

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^03[0-4][0-9]{8}$", message = "Phone number must be 11 digits and start with 03 (e.g., 03212345678)")
    private String phoneNumber;

    private String address;

    @NotBlank(message = "Confirm password is required")
    private String confirmPassword;

    private Role role; // Added role field
}