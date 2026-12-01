package esprit.canditature.entity;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity
@Table(name="applications",uniqueConstraints=@UniqueConstraint(name="uk_candidate_job",columnNames={"candidate_id","job_id"}))
public class Candidature {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="candidate_id",nullable=false) private Long candidateId;
 @Column(name="job_id",nullable=false) private Long jobId;
 @Column(nullable=false,length=4000) private String motivation;
 @Column(nullable=false) private LocalDate applicationDate;
 protected Candidature() {}
 public Candidature(Long candidateId,Long jobId,String motivation,LocalDate date){this.candidateId=candidateId;this.jobId=jobId;this.motivation=motivation;this.applicationDate=date;}
 public Long getId(){return id;} public Long getCandidateId(){return candidateId;} public Long getJobId(){return jobId;} public String getMotivation(){return motivation;} public LocalDate getApplicationDate(){return applicationDate;}
 public void setMotivation(String motivation){this.motivation=motivation;} public void setApplicationDate(LocalDate date){this.applicationDate=date;}
}
