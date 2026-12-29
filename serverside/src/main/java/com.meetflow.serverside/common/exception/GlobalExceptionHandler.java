package com.meetflow.serverside.common.exception;

import com.meetflow.serverside.common.dto.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiError> handleApp(AppException ex, HttpServletRequest req) {
        return build(ex.getStatus(), ex.getMessage(), req.getRequestURI());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleIntegrity(DataIntegrityViolationException ex, HttpServletRequest req) {
        String cause = String.valueOf(ex.getMostSpecificCause().getMessage());
        log.warn("Data integrity violation: {}", cause);
        return build(HttpStatus.CONFLICT, cause.contains("ex_meetings_host_no_overlap")
                ? "This time overlaps with another meeting of yours" : "This data conflicts with an existing record", req.getRequestURI());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleDenied(AccessDeniedException ex, HttpServletRequest req) {
        return build(HttpStatus.FORBIDDEN, "You do not have permission to do this", req.getRequestURI());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleAny(Exception ex, HttpServletRequest req) {
        log.error("Unexpected error on {}", req.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong on our side", req.getRequestURI());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        Map<String, String> fields = new LinkedHashMap<>();
        ex.getBindingResult()
          .getFieldErrors()
          .forEach(fe -> fields.putIfAbsent(fe.getField(), fe.getDefaultMessage()));

        return ResponseEntity.badRequest()
                             .body(new ApiError(Instant.now(), 400, "Bad Request", "Validation failed", path(request), fields));
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                             HttpStatusCode statusCode, WebRequest request) {
        String message = (ex instanceof ErrorResponse er) ? er.getBody().getDetail() : ex.getMessage();
        HttpStatus s = HttpStatus.resolve(statusCode.value());
        
        return ResponseEntity.status(statusCode).headers(headers)
                             .body(new ApiError(Instant.now(), statusCode.value(), s != null ? s.getReasonPhrase() : "Error", message, path(request), null));
    }

    private static String path(WebRequest r) {
        return r instanceof ServletWebRequest s ? s.getRequest().getRequestURI() : "";
    }

    private static ResponseEntity<ApiError> build(HttpStatus st, String msg, String path) {
        return ResponseEntity.status(st)
                             .body(new ApiError(Instant.now(), st.value(), st.getReasonPhrase(), msg, path, null));
    }
}
