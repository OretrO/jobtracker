package fr.jobtracker.dto;

import fr.jobtracker.domain.ApplicationSource;
import fr.jobtracker.domain.ContractType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.hibernate.validator.constraints.URL;
import org.springframework.format.annotation.DateTimeFormat;

public record ApplicationForm(
        @NotNull Long companyId,
        Long contactId,
        @NotBlank @Size(max = 150) String position,
        @NotNull ContractType type,
        @Size(max = 500) @URL(regexp = "^https?://.*") String offerUrl,
        @PastOrPresent @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate appliedOn,
        @NotNull ApplicationSource source) {

    public static ApplicationForm forCompany(Long companyId) {
        return new ApplicationForm(companyId, null, null, null, null, null, null);
    }
}
