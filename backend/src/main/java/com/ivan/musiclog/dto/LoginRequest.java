package com.ivan.musiclog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {

    @NotBlank(message = "Username or E-mail are required")
    @Size(max = 255)
    private String identifier;

    @NotBlank(message = "Password is required")
    @Size(max = 72, message = "Password is too long")
    private String password;

}
