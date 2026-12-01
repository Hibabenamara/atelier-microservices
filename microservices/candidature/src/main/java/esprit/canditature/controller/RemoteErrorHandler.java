package esprit.canditature.controller;
import feign.FeignException;
import feign.codec.DecodeException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestControllerAdvice
public class RemoteErrorHandler {
 @ExceptionHandler(FeignException.NotFound.class) public ProblemDetail missing(FeignException e){return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,"Candidate or job not found");}
 @ExceptionHandler(DecodeException.class) public ProblemDetail decode(DecodeException e){return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY,"Invalid remote response");}
 @ExceptionHandler(FeignException.class) public ProblemDetail remote(FeignException e){return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,"Remote service unavailable");}
 @ExceptionHandler(DataIntegrityViolationException.class) public ProblemDetail duplicate(DataIntegrityViolationException e){return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,"Candidature violates a database constraint");}
}
