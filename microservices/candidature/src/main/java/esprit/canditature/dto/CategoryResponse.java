package esprit.canditature.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** JSON reçu de JOB (catégorie du job). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CategoryResponse(Long id, String name, String description) {}
