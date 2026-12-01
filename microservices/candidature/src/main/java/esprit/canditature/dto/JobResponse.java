package esprit.canditature.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate;

/** JSON reçu de JOB : GET /api/jobs/{id}. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record JobResponse(Long id, String name, String description, Boolean available,
                          LocalDate date, CategoryResponse category) {}
