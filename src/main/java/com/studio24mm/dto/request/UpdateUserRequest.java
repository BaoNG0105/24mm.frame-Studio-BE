package com.studio24mm.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDate;

public record UpdateUserRequest(
        @NotBlank @Size(max = 120)
        String fullName,

        @Size(max = 32)
        String gender,

        @Past
        LocalDate dob,

        @Size(max = 500)
        String address,

        @Size(max = 2048)
        @URL(regexp = "(?i)https?://\\S+", message = "Avatar URL must be a valid HTTP or HTTPS URL.")
        String avatarUrl) {
}
