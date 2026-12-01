package esprit.canditature.repository;
import esprit.canditature.entity.Candidature;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;
public interface CandidatureRepository extends JpaRepository<Candidature,Long> {
 boolean existsByCandidateIdAndJobId(Long candidateId,Long jobId);
 @Query("select a from Candidature a where (:candidateId is null or a.candidateId = :candidateId) and (:jobId is null or a.jobId = :jobId) order by a.id desc")
 List<Candidature> search(@Param("candidateId") Long candidateId,@Param("jobId") Long jobId);
}
