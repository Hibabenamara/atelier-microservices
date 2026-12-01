package esprit.canditature.service;

import esprit.canditature.dto.*;
import esprit.canditature.entity.Candidature;
import java.util.List;

public interface ICandidatureService {
    CandidatureResponse add(CandidatureRequest request);
    Candidate candidate(Long id);
    List<Candidature> list(Long candidateId, Long jobId);
    CandidatureResponse detail(Long id);
    Candidature update(Long id, UpdateCandidatureRequest request);
    void delete(Long id);
}
