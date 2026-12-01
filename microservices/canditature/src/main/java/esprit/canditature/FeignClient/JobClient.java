package esprit.canditature.FeignClient;

import esprit.canditature.dto.JobResponse;

public interface JobClient {
    JobResponse findById(Long aLong);
}
