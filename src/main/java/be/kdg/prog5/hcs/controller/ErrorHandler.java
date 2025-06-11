package be.kdg.prog5.hcs.controller;

import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;
import org.springframework.boot.json.JsonParseException;
import org.springframework.expression.spel.SpelEvaluationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;

/**
 * This class handles all exceptions that are thrown in the application.
 */
@ControllerAdvice
public class ErrorHandler {
    /**
     * Handles NotFoundException.
     *
     * @param e the NotFoundException that was thrown
     * @param request the request that was made
     * @return a ModelAndView with the error page or a ResponseEntity with the error message
     */
    @ExceptionHandler(NotFoundException.class)
    public Object handleNotFound(final NotFoundException e,
                                 final HttpServletRequest request) {
        final boolean isApi = request.getRequestURI().startsWith("/api");
        if (isApi) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorDto(e.getMessage()));
        }
        final ModelAndView modelAndView = new ModelAndView("not-found");
        modelAndView.setStatus(HttpStatus.NOT_FOUND);
        modelAndView.addObject("message", e.getMessage());
        return modelAndView;
    }

    /**
     * Handles MethodArgumentNotValidException.
     *
     * @param ex the MethodArgumentNotValidException that was thrown
     * @return a ResponseEntity with the error message
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorDto> handleValidationException(final MethodArgumentNotValidException ex) {
        final ValidationErrorDto errorDto = new ValidationErrorDto();
        ex.getBindingResult().getFieldErrors().forEach(fieldError ->
                errorDto.addError(fieldError.getField(), fieldError.getDefaultMessage())
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDto);
    }

    /**
     * Handles ConflictException.
     *
     * @param ex the ConflictException that was thrown
     * @return a ResponseEntity with the error message
     */
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorDto> handleConflictException(final ConflictException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(new ErrorDto(ex.getMessage()));
    }

    /**
     * @param message the error message
     */
    public record ErrorDto(String message) {
    }

    /**
     * Handles AccessDeniedException.
     *
     * @param ex the AccessDeniedException that was thrown
     * @param request the HttpServletRequest that was made
     * @return a ModelAndView with the error page or a ResponseEntity with the error message
     */
    // Handle Spring Security 6+ AuthorizationDeniedException
    @ExceptionHandler(AuthorizationDeniedException.class)
    public Object handleAuthorizationDeniedException(final AuthorizationDeniedException ex, final HttpServletRequest request) {
        return this.handleAccessDenied(ex, request);
    }

    /**
     * Handles AccessDeniedException.
     *
     * @param ex the AccessDeniedException that was thrown
     * @param request the HttpServletRequest that was made
     * @return a ModelAndView with the error page or a ResponseEntity with the error message
     */
    // Handle legacy AccessDeniedException
    @ExceptionHandler(AccessDeniedException.class)
    public Object handleAccessDeniedException(final AccessDeniedException ex, final HttpServletRequest request) {
        return this.handleAccessDenied(ex, request);
    }

    private Object handleAccessDenied(final AccessDeniedException ex, final HttpServletRequest request) {
        final boolean isApi = request.getRequestURI().startsWith("/api");

        if (isApi) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(new ErrorDto(ex.getMessage()));
        }

        final ModelAndView modelAndView = new ModelAndView("access-denied");
        modelAndView.setStatus(HttpStatus.FORBIDDEN);
        modelAndView.addObject("errorMessage", "Access Denied");
        modelAndView.addObject("errorCause", ex.getMessage());
        return modelAndView;
    }

    /**
     *  Handles SpelEvaluationException.
     *
     * @param ex the SpelEvaluationException that was thrown
     * @param request the HttpServletRequest that was made
     * @return a ModelAndView with the error page or a ResponseEntity with the error message
     */
    // Handle SpEL evaluation exceptions (like those from @PreAuthorize)
    @ExceptionHandler(SpelEvaluationException.class)
    public Object handleSpelEvaluationException(final SpelEvaluationException ex, final HttpServletRequest request) {
        final boolean isApi = request.getRequestURI().startsWith("/api");

        // Check if the root cause is a NotFoundException
        Throwable cause = ex.getCause();
        while (cause != null) {
            switch (cause) {
                case final NotFoundException notFoundException -> {
                    return this.handleNotFound(notFoundException, request);
                }
                case final AuthorizationDeniedException authorizationDeniedException -> {
                    return this.handleAuthorizationDeniedException(authorizationDeniedException, request);
                }
                case final AccessDeniedException accessDeniedException -> {
                    return this.handleAccessDeniedException(accessDeniedException, request);
                }
                default -> {
                }
            }
            cause = cause.getCause();
        }

        // If no specific exception found, treat as general error
        if (isApi) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorDto("Authorization evaluation failed: " + ex.getMessage()));
        }

        final ModelAndView modelAndView = new ModelAndView("error");
        modelAndView.addObject("errorMessage", "Authorization evaluation failed");
        modelAndView.addObject("errorCause", ex.getMessage());
        return modelAndView;
    }

    /**
     *  Handle IllegalArgumentException.
     *
     * @param ex The IllegalArgumentException that was thrown.
     * @param request The request that was made.
     * @return a ModelAndView with the error page or a ResponseEntity with the error message
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public Object handleIllegalArgumentException(final IllegalArgumentException ex, final HttpServletRequest request) {
        final boolean isApi = request.getRequestURI().startsWith("/api");

        // Check if this is a @PreAuthorize evaluation failure
        if (ex.getMessage() != null && ex.getMessage().contains("Failed to evaluate expression")) {

            // Try to extract the underlying cause
            Throwable cause = ex.getCause();
            while (cause != null) {
                switch (cause) {
                    case final NotFoundException notFoundException -> {
                        return this.handleNotFound(notFoundException, request);
                    }
                    case final ConflictException conflictException -> {
                        return this.handleConflictException(conflictException);
                    }
                    case final AuthorizationDeniedException authorizationDeniedException -> {
                        return this.handleAuthorizationDeniedException(authorizationDeniedException, request);
                    }
                    case final AccessDeniedException accessDeniedException -> {
                        return this.handleAccessDeniedException(accessDeniedException, request);
                    }
                    default -> {
                    }
                }
                cause = cause.getCause();
            }

            // If we can't find a specific cause, return 403 for authorization failures
            if (isApi) {
                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(new ErrorDto("Access denied during authorization check"));
            }

            final ModelAndView modelAndView = new ModelAndView("access-denied");
            modelAndView.setStatus(HttpStatus.FORBIDDEN); // This is crucial!
            modelAndView.addObject("errorMessage", "Access Denied");
            modelAndView.addObject("errorCause", "Authorization check failed");
            return modelAndView;
        }

        // For other IllegalArgumentExceptions, treat as bad request
        if (isApi) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorDto(ex.getMessage()));
        }

        final ModelAndView modelAndView = new ModelAndView("error");
        modelAndView.addObject("errorMessage", ex.getMessage());
        return modelAndView;
    }

    /**
     * Handle general errors.
     *
     * @param e the general exception
     * @param request the request
     * @return a ModelAndView with the error page or a ResponseEntity with the error message
     */
    @ExceptionHandler(Exception.class)
    public Object handleGeneralError(final Exception e, final HttpServletRequest request) {
        final boolean isApi = request.getRequestURI().startsWith("/api");

        // Unwrap to check if root cause is NotFoundException
        Throwable cause = e;
        while (cause.getCause() != null) {
            cause = cause.getCause();
        }

        // Check for NotFoundException
        switch (cause) {
            case final NotFoundException notFound -> {
                return this.handleNotFound(notFound, request);
            }

            // Check for AuthorizationDeniedException
            case final AuthorizationDeniedException authorizationDeniedException -> {
                return this.handleAuthorizationDeniedException(authorizationDeniedException, request);
            }

            // Check for AccessDeniedException
            case final AccessDeniedException accessDeniedException -> {
                return this.handleAccessDeniedException(accessDeniedException, request);
            }
            default -> {
            }
        }

        if (isApi) {
            // Return JSON error response
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorDto("An unexpected error occurred: " + e.getMessage()));
        }

        // Return HTML error view
        final ModelAndView modelAndView = new ModelAndView("error");
        modelAndView.addObject("errorMessage", e.getMessage());
        modelAndView.addObject("errorCause", e.getCause() != null ? e.getCause().toString() : "No cause available");

        final StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        modelAndView.addObject("stackTrace", sw.toString());

        return modelAndView;
    }

    /**
     * Handles HttpMessageNotReadableExceptions.
     *
     * @param ex The HttpMessageNotReadableException that was thrown.
     * @param request The HttpServletRequest that was being processed when the exception was thrown.
     * @return A ResponseEntity containing an ErrorDto with the error message, or a ModelAndView with the error view.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Object handleHttpMessageNotReadableException(final HttpMessageNotReadableException ex, final HttpServletRequest request) {
        final boolean isApi = request.getRequestURI().startsWith("/api");

        String errorMessage = "Invalid request format";

        // Extract more specific error message if available
        if (ex.getCause() instanceof JsonParseException) {
            errorMessage = "Invalid JSON format: " + ex.getCause().getLocalizedMessage();
        } else if (ex.getMessage() != null) {
            errorMessage = "Invalid request format: " + ex.getMessage();
        }

        if (isApi) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorDto(errorMessage));
        }

        final ModelAndView modelAndView = new ModelAndView("error");
        modelAndView.setStatus(HttpStatus.BAD_REQUEST);
        modelAndView.addObject("errorMessage", errorMessage);
        return modelAndView;
    }

    /**
     * A DTO for validation errors.
     */
    @Getter
    public static class ValidationErrorDto {
        private final Map<String, String> errors = new HashMap<>();

        public void addError(final String field, final String message) {
            this.errors.put(field, message);
        }
    }
}