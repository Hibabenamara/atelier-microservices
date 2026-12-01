package esprit.canditature;
import esprit.canditature.feignClient.*;
import esprit.canditature.dto.*;
import esprit.canditature.entity.Candidature;
import esprit.canditature.repository.CandidatureRepository;
import esprit.canditature.service.CandidatureService;
import org.junit.jupiter.api.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class CandidatureServiceTest {
 CandidatureRepository repo=mock(CandidatureRepository.class);
 CandidatClient candidates=mock(CandidatClient.class);
 JobClient jobs=mock(JobClient.class);
 CandidatureService service=new CandidatureService(repo,candidates,jobs);
 @BeforeEach void setup(){when(candidates.findById(1L)).thenReturn(new Candidate(1L,"Badia","Test","test@example.com",null));when(jobs.findById(2L)).thenReturn(new JobResponse(2L,"Developer","Java",true,LocalDate.now(),new CategoryResponse(3L,"IT","Technology")));when(repo.saveAndFlush(any(Candidature.class))).thenAnswer(i->i.getArgument(0));}
 CandidatureRequest request(){return new CandidatureRequest(1L,2L,"Interested",null);}
 @Test void createsWithToday(){assertEquals(LocalDate.now(),service.add(request()).applicationDate());}
 @Test void returnsEnrichedResponse(){CandidatureResponse response=service.add(request());assertEquals(1L,response.candidate().id());assertEquals(2L,response.job().id());assertEquals("IT",response.job().category().name());verify(candidates,times(1)).findById(1L);verify(jobs,times(1)).findById(2L);}
 @Test void rejectsDuplicate(){when(repo.existsByCandidateIdAndJobId(1L,2L)).thenReturn(true);assertEquals(409,assertThrows(ResponseStatusException.class,()->service.add(request())).getStatusCode().value());verify(repo,never()).saveAndFlush(any());}
 @Test void rejectsClosedJob(){when(jobs.findById(2L)).thenReturn(new JobResponse(2L,"Developer","Java",false,LocalDate.now(),null));assertEquals(409,assertThrows(ResponseStatusException.class,()->service.add(request())).getStatusCode().value());}
 @Test void rejectsFutureDate(){assertEquals(400,assertThrows(ResponseStatusException.class,()->service.add(new CandidatureRequest(1L,2L,"Interested",LocalDate.now().plusDays(1)))).getStatusCode().value());}
 @Test void rejectsInvalidRemoteResponse(){when(candidates.findById(1L)).thenReturn(null);assertEquals(502,assertThrows(ResponseStatusException.class,()->service.add(request())).getStatusCode().value());}
}
