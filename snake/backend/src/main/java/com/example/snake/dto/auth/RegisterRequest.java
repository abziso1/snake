package com.example.snake.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "Username is required")
    @Size(min = 4, max = 20, message = "Username length must be between 4 and 20")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Username can only contain letters, numbers, and underscores")
    private String username;

    @NotBlank(message = "Nickname is required")
    @Size(min = 2, max = 20, message = "Nickname length must be between 2 and 20")
    private String nickname;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 32, message = "Password length must be between 6 and 32")
    private String password;
}
