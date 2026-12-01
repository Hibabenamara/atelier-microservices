package esprit.canditature.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
public record UpdateCandidatureRequest(@Size(min=1,max=4000) String motivation, @PastOrPresent LocalDate applicationDate) {}
