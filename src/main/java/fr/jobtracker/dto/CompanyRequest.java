package fr.jobtracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record CompanyRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 255) @URL(regexp = "^https?://.*") String website,
        @Size(max = 100) String sector,
        @Size(max = 100) String city,
        @Size(max = 2000) String notes) {
}
