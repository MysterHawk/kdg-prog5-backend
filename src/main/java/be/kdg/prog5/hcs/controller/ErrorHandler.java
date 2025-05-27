package be.kdg.prog5.hcs.controller;


import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class ErrorHandler {
    @ExceptionHandler({NotFoundException.class})
    public Object handleNotFound(final NotFoundException e,
                                 final HttpServletRequest request) {
        final boolean isApi = request.getRequestURI().startsWith("/api");
        if (isApi) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorDto(e.getMessage()));
        }
        final ModelAndView modelAndView = new ModelAndView("not-found");
        modelAndView.addObject("message", e.getMessage());
        return modelAndView;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorDto> handleValidationException(final MethodArgumentNotValidException ex) {
        final ValidationErrorDto errorDto = new ValidationErrorDto();
        ex.getBindingResult().getFieldErrors().forEach(fieldError ->
                errorDto.addError(fieldError.getField(), fieldError.getDefaultMessage())
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDto);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorDto> handleConflictException(final ConflictException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(new ErrorDto(ex.getMessage()));
    }

    public record ErrorDto(String message) {
    }

    @ExceptionHandler(Exception.class)
    public Object handleGeneralError(final Exception e, final HttpServletRequest request) {
        final boolean isApi = request.getRequestURI().startsWith("/api");

        // Unwrap to check if root cause is NotFoundException
        Throwable cause = e;
        while (cause.getCause() != null) {
            cause = cause.getCause();
        }

        // Check for NotFoundException
        if (cause instanceof final NotFoundException notFound) {
            return handleNotFound(notFound, request);
        }

        // Check for AccessDeniedException
        if (cause instanceof AccessDeniedException) {
            return handleAccessDeniedException((AccessDeniedException) cause, request);
        }

        if (isApi) {
            // Return JSON error response
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorDto("An unexpected error occurred: " + e.getMessage()));
        }

        // Return HTML error view
        final ModelAndView modelAndView = new ModelAndView("error"); // maps to error.html or error.jsp
        modelAndView.addObject("errorMessage", e.getMessage());
        modelAndView.addObject("errorCause", e.getCause() != null ? e.getCause().toString() : "No cause available");

        final StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        modelAndView.addObject("stackTrace", sw.toString());

        return modelAndView;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public Object handleAccessDeniedException(final AccessDeniedException ex, final HttpServletRequest request) {
        final boolean isApi = request.getRequestURI().startsWith("/api");

        if (isApi) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN) // 403
                    .body(new ErrorDto(ex.getMessage()));
        }

        final ModelAndView modelAndView = new ModelAndView("access-denied");
        modelAndView.addObject("errorMessage", "Access Denied");
        modelAndView.addObject("errorCause", ex.getMessage());
        return modelAndView;
    }

    @Getter
    public static class ValidationErrorDto {
        private final Map<String, String> errors = new HashMap<>();

        public void addError(final String field, final String message) {
            errors.put(field, message);
        }
    }
}
