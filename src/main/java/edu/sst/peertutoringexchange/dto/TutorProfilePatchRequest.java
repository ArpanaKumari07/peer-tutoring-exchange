package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

// Body of PATCH /api/profiles/{id}.
// Every field is optional. A null or missing field means "do not change it".
// The pattern "has at least one non-space character" rejects blank text but allows null.
public record TutorProfilePatchRequest(
        @Pattern(regexp = "(?s)\\s*\\S.*", message = "must not be blank") @Size(max = 100) String name,
        @Pattern(regexp = "(?s)\\s*\\S.*", message = "must not be blank") @Email @Size(max = 254) String email,
        @Pattern(regexp = "(?s)\\s*\\S.*", message = "must not be blank") @Size(max = 1000) String bio,
        @Size(min = 1, message = "must not be empty") List<@NotBlank @Size(max = 50) String> tags) {
}
