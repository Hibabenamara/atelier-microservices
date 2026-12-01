package esprit.canditature.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
public record CandidatureRequest(@NotNull @Positive Long candidateId, @NotNull @Positive Long jobId, @NotBlank @Size(max=4000) String motivation, @PastOrPresent LocalDate applicationDate) {}
