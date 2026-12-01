package esprit.canditature.controller;
import esprit.canditature.dto.*;
import esprit.canditature.entity.Candidature;
import esprit.canditature.service.ICandidatureService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.util.List;
@RestController @RequestMapping("/mic3/candidature")
public class CandidatureController {
 private final ICandidatureService service;
 public CandidatureController(ICandidatureService service){this.service=service;}
 @GetMapping("/candidat/{id}") public Candidate candidate(@PathVariable Long id){return service.candidate(id);}
 @GetMapping("/applications") public List<Candidature> list(@RequestParam(required=false) Long candidateId,@RequestParam(required=false) Long jobId){return service.list(candidateId,jobId);}
 @GetMapping("/applications/{id}") public CandidatureResponse detail(@PathVariable Long id){return service.detail(id);}
 @PostMapping("/applications") public ResponseEntity<CandidatureResponse> create(@Valid @RequestBody CandidatureRequest request){CandidatureResponse a=service.add(request);return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(a.id()).toUri()).body(a);}
 @PutMapping("/applications/{id}") public Candidature update(@PathVariable Long id,@Valid @RequestBody UpdateCandidatureRequest request){return service.update(id,request);}
 @DeleteMapping("/applications/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){service.delete(id);return ResponseEntity.noContent().build();}
}
