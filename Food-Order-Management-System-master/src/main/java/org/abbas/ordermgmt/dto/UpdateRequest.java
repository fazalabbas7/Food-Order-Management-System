package org.abbas.ordermgmt.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateRequest {
    // @NotBlank(message = "Username is required") // Removed username
    // @Size(min = 3, max = 20, message = "Username must be between 3 and 20 characters") // Removed username
    // @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Username can only contain letters, numbers, and underscores") // Removed username
    // private String username; // Removed username

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^03[0-4][0-9]{8}$", message = "Phone number must be 11 digits and start with 03 (e.g., 03212345678)")
    private String phoneNumber;

    private String address;

    private String password;
}