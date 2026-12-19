package fr.jobtracker.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record ContactForm(
        @NotBlank @Size(max = 100) String fullName,
        @Size(max = 100) String position,
        @Email @Size(max = 150) String email,
        @Size(max = 30) String phone,
        @URL(regexp = "^https?://.*", message = "{contact.linkedinUrl.invalid}") @Size(max = 255) String linkedinUrl) {

    public static ContactForm empty() {
        return new ContactForm(null, null, null, null, null);
    }
}
