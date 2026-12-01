package esprit.canditature.service;

import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.repository.CandidatureRepository;
import esprit.canditature.dto.Candidate;
import esprit.canditature.dto.CandidatureRequest;
import esprit.canditature.dto.CandidatureResponse;
import esprit.canditature.dto.JobResponse;
import esprit.canditature.entity.Candidature;
import esprit.canditature.service.ICandidatureServices;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@Service
public class CandidatureService implements ICandidatureServices {

    private final CandidatureRepository repository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public CandidatureService(CandidatureRepository repository,
                              CandidatClient candidatClient,
                              JobClient jobClient) {
        this.repository = repository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    @Override
    public CandidatureResponse add(CandidatureRequest request) {
        // Règle 5 : applicationDate ne peut pas être dans le futur (400 Bad Request)
        if (request.applicationDate() != null && request.applicationDate().isAfter(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La date de candidature ne peut pas être dans le futur"
            );
        }

        // Règles 1 & 2 : le candidat et le job doivent exister (404 via FeignException.NotFound)
        Candidate candidate = candidatClient.findById(request.candidateId());
        JobResponse job = jobClient.findById(request.jobId());

        // Règle 3 : le job doit être disponible (409 Conflict)
        if (!Boolean.TRUE.equals(job.available())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cette offre d'emploi n'est plus disponible"
            );
        }

        // Règle 4 : un candidat ne peut postuler qu'une seule fois au même job (409 Conflict)
        if (repository.existsByCandidateIdAndJobId(request.candidateId(), request.jobId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ce candidat a déjà postulé à cette offre"
            );
        }

        Candidature candidature = new Candidature();
        candidature.setCandidateId(request.candidateId());
        candidature.setJobId(request.jobId());
        candidature.setMotivation(request.motivation());
        candidature.setApplicationDate(
                request.applicationDate() != null ? request.applicationDate() : LocalDate.now()
        );

        Candidature saved = repository.save(candidature);

        return toResponse(saved, candidate, job);
    }

    private CandidatureResponse toResponse(Candidature c, Candidate candidate, JobResponse job) {
        return new CandidatureResponse(
                c.getId(),
                c.getMotivation(),
                c.getApplicationDate(),
                candidate,
                job
        );
    }
}