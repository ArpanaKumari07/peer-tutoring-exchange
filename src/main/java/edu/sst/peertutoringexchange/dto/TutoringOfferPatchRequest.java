package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

// Body of PATCH /api/listings/{id}.
// Every field is optional. A null or missing field means "do not change it".
public record TutoringOfferPatchRequest(
        @Pattern(regexp = "(?s)\\s*\\S.*", message = "must not be blank") @Size(max = 150) String title,
        @Pattern(regexp = "(?s)\\s*\\S.*", message = "must not be blank") @Size(max = 1000) String description,
        @Size(min = 1, message = "must not be empty") List<@NotBlank @Size(max = 50) String> tags,
        Long ownerId) {
}
