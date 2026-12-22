package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

// Body of PUT /api/listings/{id}. All editable fields must be sent.
public record TutoringOfferReplaceRequest(
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 1000) String description,
        @NotEmpty List<@NotBlank @Size(max = 50) String> tags,
        @NotNull Long ownerId) {
}
