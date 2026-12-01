package esprit.canditature.Service;

import esprit.canditature.dto.CandidatureRequest;
import esprit.canditature.dto.CandidatureResponse;
import esprit.canditature.entity.Candidature;

import java.util.List;

public interface ICandidatureServices {

    CandidatureResponse add(CandidatureRequest request);
}