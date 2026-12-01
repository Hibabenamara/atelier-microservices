package esprit.canditature.service;
import esprit.canditature.feignClient.*;
import esprit.canditature.dto.*;
import esprit.canditature.entity.Candidature;
import esprit.canditature.repository.CandidatureRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.LocalDate;
import java.util.List;
@Service
public class CandidatureService implements ICandidatureService {
 private final CandidatureRepository repo; private final CandidatClient candidates; private final JobClient jobs;
 public CandidatureService(CandidatureRepository repo,CandidatClient candidates,JobClient jobs){this.repo=repo;this.candidates=candidates;this.jobs=jobs;}
 public Candidate candidate(Long id){Candidate c=candidates.findById(id); if(c==null || !id.equals(c.id())) throw error(HttpStatus.BAD_GATEWAY,"Invalid candidate response"); return c;}
 private JobResponse job(Long id){JobResponse j=jobs.findById(id);if(j==null || !id.equals(j.id()) || j.available()==null) throw error(HttpStatus.BAD_GATEWAY,"Invalid job response");return j;}
 public List<Candidature> list(Long candidateId,Long jobId){return repo.search(candidateId,jobId);}
 private Candidature find(Long id){return repo.findById(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Candidature not found"));}
 public CandidatureResponse detail(Long id){Candidature a=find(id);return toResponse(a,candidate(a.getCandidateId()),job(a.getJobId()));}
 @Override
 @Transactional public CandidatureResponse add(CandidatureRequest r){
  Candidate c=candidate(r.candidateId()); JobResponse j=job(r.jobId());
  if(!j.available()) throw error(HttpStatus.CONFLICT,"Job is closed");
  if(repo.existsByCandidateIdAndJobId(r.candidateId(),r.jobId())) throw error(HttpStatus.CONFLICT,"Already applied");
  LocalDate date=r.applicationDate()==null?LocalDate.now():r.applicationDate(); checkDate(date); checkMotivation(r.motivation());
  Candidature saved=repo.saveAndFlush(new Candidature(r.candidateId(),r.jobId(),r.motivation(),date));
  return toResponse(saved,c,j);
 }
 @Transactional public Candidature update(Long id,UpdateCandidatureRequest r){Candidature a=find(id);if(r.motivation()==null && r.applicationDate()==null)throw error(HttpStatus.BAD_REQUEST,"Provide motivation or applicationDate");if(r.motivation()!=null){checkMotivation(r.motivation());a.setMotivation(r.motivation());}if(r.applicationDate()!=null){checkDate(r.applicationDate());a.setApplicationDate(r.applicationDate());}return repo.save(a);}
 @Transactional public void delete(Long id){repo.delete(find(id));}
 private CandidatureResponse toResponse(Candidature c,Candidate candidate,JobResponse job){return new CandidatureResponse(c.getId(),c.getMotivation(),c.getApplicationDate(),candidate,job);}
 private void checkDate(LocalDate date){if(date.isAfter(LocalDate.now()))throw error(HttpStatus.BAD_REQUEST,"Future date not allowed");}
 private void checkMotivation(String motivation){if(motivation==null || motivation.isBlank() || motivation.length()>4000)throw error(HttpStatus.BAD_REQUEST,"Invalid motivation");}
 private ResponseStatusException error(HttpStatus status,String message){return new ResponseStatusException(status,message);}
}
