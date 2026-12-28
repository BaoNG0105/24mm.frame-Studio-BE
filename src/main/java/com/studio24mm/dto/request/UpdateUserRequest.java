package com.studio24mm.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateUserRequest(
        @NotBlank @Size(max = 120)
        String fullName,

        @Size(max = 32)
        String gender,

        @Past
        LocalDate dob,

        @Size(max = 500)
        String address) {
}
