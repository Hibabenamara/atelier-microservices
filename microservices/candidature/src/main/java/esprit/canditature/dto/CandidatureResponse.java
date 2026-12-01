package esprit.canditature.dto;

import java.time.LocalDate;

/** Réponse complète : candidature, candidat et job. */
public record CandidatureResponse(Long id, String motivation, LocalDate applicationDate,
                                  Candidate candidate, JobResponse job) {}
