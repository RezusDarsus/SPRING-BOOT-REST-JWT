package com.rezi.rest.models.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChangePasswordRequest {

    @NotBlank(message = "Username must not be blank")
    private String username;

    @NotBlank(message = "Current password is required")
    private String oldPassword;

    @NotBlank(message = "New password cannot be empty")
    private String newPassword;
}
