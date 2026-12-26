package pl.shopflow.common;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tools.jackson.databind.exc.InvalidFormatException;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex,
                                                                   HttpServletRequest request) {
        return buildErrorResponse("Validation error",
                request.getRequestURI(),
                ErrorCode.VALIDATION_ERROR,
                ex.getFieldErrors());
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<?> handleBusinessException(BusinessException ex, HttpServletRequest request) {
        return buildErrorResponse(
                ex.getMessage(),
                request.getRequestURI(),
                ex.getCode(),
                null
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex,
                                                                   HttpServletRequest request) {
        if (ex.getCause() instanceof InvalidFormatException) {
            InvalidFormatException invalidFormatException = (InvalidFormatException) ex.getCause();

            if (invalidFormatException.getTargetType().isEnum()) {
                Object requestedValue = invalidFormatException.getValue();
                List<Object> allowedValues = List.of(invalidFormatException.getTargetType().getEnumConstants());
                String fieldName = invalidFormatException.getPath().getLast().getPropertyName();

                return buildErrorResponse(
                        "Invalid value '" + requestedValue + "' for field '" + fieldName + "'. Allowed values are '" +
                                allowedValues + "'",
                        request.getRequestURI(),
                        ErrorCode.INVALID_ENUM_VALUE,
                        null
                );
            }
        }

        return buildErrorResponse("Malformed request body", request.getRequestURI(), ErrorCode.MALFORMED_REQUEST, null);
    }

    private ResponseEntity buildErrorResponse(String message, String url, ErrorCode code, List<FieldError> errors) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(code.getStatus(), message);

        problem.setInstance(URI.create(url));
        problem.setProperty("code", code);
        problem.setProperty("timestamp", Instant.now());

        if (errors != null) {
            problem.setProperty("errors", getErrors(errors));
        }

        return ResponseEntity.status(code.getStatus()).body(problem);
    }

    private Map<String, String> getErrors(List<FieldError> errors) {
        return errors.stream().collect(
                Collectors.toMap(
                        FieldError::getField,
                        FieldError::getDefaultMessage,
                        (a, b) -> a
                )
        );
    }
}
