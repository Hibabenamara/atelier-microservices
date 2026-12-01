package esprit.canditature.dto;
@com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown=true)
public record Address(Long id, String street, String houseNumber, String zipCode, Long candidateId) {}
