package esprit.canditature.dto;
@com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown=true)
public record Candidate(Long id, String firstname, String lastname, String email, Address address) {}
