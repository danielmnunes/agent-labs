package br.dev.eventos.web;

import br.dev.eventos.domain.DomainValidationException;
import br.dev.eventos.domain.ReservaExpiredException;
import br.dev.eventos.domain.ReservationConflictException;
import br.dev.eventos.domain.ResourceNotFoundException;
import br.dev.eventos.domain.ValidationError;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.net.URI;
import java.util.List;

/**
 * Advice da aplicação. Roda com precedência máxima para que o
 * {@code ProblemDetailsExceptionHandler} auto-configurado pelo Spring Boot
 * (habilitado por {@code spring.mvc.problemdetails.enabled=true}) não responda
 * antes e descarte o contrato de {@code type}, {@code title} e {@code errors}
 * usado pela API.
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApiExceptionHandler {

    private static final URI VALIDATION_TYPE = URI.create("https://errors.eventos.dev/validation-error");
    private static final URI NOT_FOUND_TYPE = URI.create("https://errors.eventos.dev/resource-not-found");
    private static final URI CONFLICT_TYPE = URI.create("https://errors.eventos.dev/reservation-conflict");
    private static final URI RESERVATION_EXPIRED_TYPE = URI.create("https://errors.eventos.dev/reservation-expired");

    @ExceptionHandler({DomainValidationException.class, MethodArgumentNotValidException.class})
    public ProblemDetail handleValidation(Exception exception) {
        List<ValidationError> errors = switch (exception) {
            case DomainValidationException domain -> domain.errors();
            case MethodArgumentNotValidException bean -> bean.getBindingResult().getFieldErrors().stream()
                    .map(fieldError -> new ValidationError(fieldError.getField(), fieldError.getDefaultMessage()))
                    .toList();
            default -> throw new IllegalStateException(
                    "Exceção de validação não suportada: " + exception.getClass().getName(), exception);
        };
        return validationProblem("Um ou mais campos são inválidos.", errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadableBody(HttpMessageNotReadableException exception) {
        return validationProblem(
                "O corpo da requisição é inválido ou está ausente.",
                List.of(new ValidationError("body", "corpo da requisição inválido ou ausente"))
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException exception) {
        return validationProblem(
                "Um ou mais parâmetros da requisição são inválidos.",
                List.of(new ValidationError(exception.getName(), "valor inválido"))
        );
    }

    @ExceptionHandler(ReservationConflictException.class)
    public ProblemDetail handleReservationConflict(ReservationConflictException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
        problem.setType(CONFLICT_TYPE);
        problem.setTitle("Conflito na reserva");
        return problem;
    }

    @ExceptionHandler(ReservaExpiredException.class)
    public ProblemDetail handleReservationExpired(ReservaExpiredException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.GONE, exception.getMessage());
        problem.setType(RESERVATION_EXPIRED_TYPE);
        problem.setTitle("Reserva expirada");
        return problem;
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
        problem.setType(NOT_FOUND_TYPE);
        problem.setTitle("Recurso não encontrado");
        return problem;
    }

    /**
     * Erros levantados pelo próprio Spring MVC (rota inexistente, método não permitido,
     * tipo de mídia não suportado, parâmetro ausente). Todos implementam
     * {@link ErrorResponse}, mas a interface não é um {@link Throwable}, então os tipos
     * precisam ser listados um a um. Mantém o mesmo contrato de {@code type} e
     * {@code title} usado nos erros de domínio.
     */
    @ExceptionHandler({
            ErrorResponseException.class,
            NoResourceFoundException.class,
            NoHandlerFoundException.class,
            HttpRequestMethodNotSupportedException.class,
            HttpMediaTypeNotSupportedException.class,
            HttpMediaTypeNotAcceptableException.class,
            MissingPathVariableException.class,
            MissingServletRequestParameterException.class,
            MissingServletRequestPartException.class,
            ServletRequestBindingException.class
    })
    public ProblemDetail handleFrameworkError(Exception exception) {
        if (!(exception instanceof ErrorResponse errorResponse)) {
            throw new IllegalStateException(
                    "Exceção de framework não implementa ErrorResponse: " + exception.getClass().getName(), exception);
        }
        ProblemDetail problem = errorResponse.getBody();
        HttpStatus status = HttpStatus.resolve(problem.getStatus());
        if (status == HttpStatus.NOT_FOUND) {
            problem.setType(NOT_FOUND_TYPE);
            problem.setTitle("Recurso não encontrado");
        } else {
            problem.setType(VALIDATION_TYPE);
            problem.setTitle(switch (status == null ? HttpStatus.INTERNAL_SERVER_ERROR : status) {
                case METHOD_NOT_ALLOWED -> "Método não permitido";
                default -> "Requisição inválida";
            });
        }
        return problem;
    }

    private ProblemDetail validationProblem(String detail, List<ValidationError> errors) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
        problem.setType(VALIDATION_TYPE);
        problem.setTitle("Requisição inválida");
        problem.setProperty("errors", errors);
        return problem;
    }
}
