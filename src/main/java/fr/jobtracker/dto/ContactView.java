package fr.jobtracker.dto;

public record ContactView(Long id, String fullName, String position, String email, String phone,
                          String linkedinUrl) {
}
