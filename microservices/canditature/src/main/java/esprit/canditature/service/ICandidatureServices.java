package esprit.canditature.service;

import esprit.canditature.dto.CandidatureRequest;
import esprit.canditature.dto.CandidatureResponse;
import esprit.canditature.dto.CandidatureUpdateRequest;

import java.util.List;

public interface ICandidatureServices {

    List<CandidatureResponse> findAll(Long candidateId, Long jobId);

    CandidatureResponse findById(Long id);

    CandidatureResponse add(CandidatureRequest request);

    CandidatureResponse update(Long id, CandidatureUpdateRequest request);

    void delete(Long id);
}
