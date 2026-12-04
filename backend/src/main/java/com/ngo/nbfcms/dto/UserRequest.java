package com.ngo.nbfcms.dto;

import com.ngo.nbfcms.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserRequest {

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    private String email;

    /** Required for new users, optional for updates (null = keep current password). */
    private String password;

    @NotNull(message = "Role is required")
    private UserRole role;

    private boolean enabled = true;
}
