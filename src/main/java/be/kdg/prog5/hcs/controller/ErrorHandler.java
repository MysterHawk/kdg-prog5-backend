package be.kdg.prog5.hcs.controller;

import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.utils.ErrorResponseFactory;
import be.kdg.prog5.hcs.webapi.dto.ValidationErrorDto;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.expression.spel.SpelEvaluationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * This class handles all exceptions that are thrown in the application.
 */
@ControllerAdvice
@RequiredArgsConstructor
@SuppressWarnings({"PMD.CommentSize"})
public class ErrorHandler {

    /**
     * Factory to create error responses.
     */
    private final ErrorResponseFactory responseFactory;

    /**
     * Handles NotFoundException.
     *
     * @param exception the NotFoundException that was thrown
     * @param request   the request that was made
     * @return ModelAndView or ResponseEntity
     */
    @ExceptionHandler(NotFoundException.class)
    public Object handleNotFound(final NotFoundException exception, final HttpServletRequest request) {
        return responseFactory.handleException(HttpStatus.NOT_FOUND, exception, request);
    }

    /**
     * Handles MethodArgumentNotValidException.
     *
     * @param exception the MethodArgumentNotValidException that was thrown
     * @return a ResponseEntity with the error message
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorDto> handleValidationException(final MethodArgumentNotValidException exception) {
        return responseFactory.createValidationErrorsResponseEntity(exception);
    }

    /**
     * Handles ConflictException.
     *
     * @param exception the ConflictException that was thrown
     * @return a ResponseEntity with the error message
     */
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorDto> handleConflictException(final ConflictException exception) {
        return responseFactory.createErrorResponseEntity(HttpStatus.CONFLICT, exception);
    }

    /**
     * @param message the error message
     */
    public record ErrorDto(String message) {
    }

    /**
     * Handles AuthorizationDeniedException.
     *
     * @param exception the AccessDeniedException that was thrown
     * @param request   the HttpServletRequest that was made
     * @return a ModelAndView with the error page or a ResponseEntity with the error message
     */
    // Handle Spring Security 6+ AuthorizationDeniedException
    @ExceptionHandler(AuthorizationDeniedException.class)
    public Object handleAuthorizationDeniedException(final AuthorizationDeniedException exception, final HttpServletRequest request) {
        return responseFactory.handleException(HttpStatus.FORBIDDEN, exception, request);
    }

    /**
     * Handles AccessDeniedException.
     *
     * @param exception the AccessDeniedException that was thrown
     * @param request   the HttpServletRequest that was made
     * @return a ModelAndView with the error page or a ResponseEntity with the error message
     */
    // Handle legacy AccessDeniedException
    @ExceptionHandler(AccessDeniedException.class)
    public Object handleAccessDeniedException(final AccessDeniedException exception, final HttpServletRequest request) {
        return responseFactory.handleException(HttpStatus.FORBIDDEN, exception, request);
    }

    /**
     * Handles SpelEvaluationException.
     *
     * @param exception the SpelEvaluationException that was thrown
     * @param request   the HttpServletRequest that was made
     * @return a ModelAndView with the error page or a ResponseEntity with the error message
     */
    // Handle SpEL evaluation exceptions (like those from @PreAuthorize)
    @ExceptionHandler(SpelEvaluationException.class)
    public Object handleSpelEvaluationException(final SpelEvaluationException exception, final HttpServletRequest request) {
        // Check if the root cause is a NotFoundException
        this.handleExceptionCause(exception, request);
        // If no specific exception found, treat as general error
        return responseFactory.handleException(HttpStatus.INTERNAL_SERVER_ERROR, exception, request);
    }

    /**
     * Handle IllegalArgumentException.
     *
     * @param exception The IllegalArgumentException that was thrown.
     * @param request   The request that was made.
     * @return a ModelAndView with the error page or a ResponseEntity with the error message
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public Object handleIllegalArgumentException(final IllegalArgumentException exception, final HttpServletRequest request) {
        final HttpStatus status;

        // Check if this is a @PreAuthorize evaluation failure
        if (exception.getMessage() != null &&
                exception.getMessage().contains("Failed to evaluate expression")) {
            // Try to extract the underlying cause
            this.handleExceptionCause(exception, request);
            // If we can't find a specific cause, return 403 for authorization failures
            status = HttpStatus.FORBIDDEN;
        } else {
            // For other IllegalArgumentExceptions, treat as a bad request
            status = HttpStatus.BAD_REQUEST;
        }
        return responseFactory.handleException(status, exception, request);
    }

    /**
     * Handle general errors.
     *
     * @param exception the general exception
     * @param request   the request
     * @return a ModelAndView with the error page or a ResponseEntity with the error message
     */
    @ExceptionHandler(Exception.class)
    public Object handleGeneralError(final Exception exception, final HttpServletRequest request) {
        // Unwrap to check if the root cause is NotFoundException
        this.handleExceptionCause(exception, request);
        // in the other cases is a 500
        return responseFactory.handleException(HttpStatus.INTERNAL_SERVER_ERROR, exception, request);
    }

    /**
     * Handles HttpMessageNotReadableExceptions.
     *
     * @param exception The HttpMessageNotReadableException that was thrown.
     * @param request   The HttpServletRequest that was being processed when the exception was thrown.
     * @return A ResponseEntity containing an ErrorDto with the error message, or a ModelAndView with the error view.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Object handleHttpMessageNotReadableException(final HttpMessageNotReadableException exception, final HttpServletRequest request) {
        return responseFactory.handleException(HttpStatus.BAD_REQUEST, exception, request);
    }

    /**
     * Checks for additional exception cause
     * sometimes it happens that an exception is thrown,
     * but in reality the cause is something else
     *
     * @param exception exception
     * @param request   request
     */
    private void handleExceptionCause(final Exception exception, final HttpServletRequest request) {
        Throwable cause = exception.getCause();
        while (cause != null) {
            switch (cause) {
                case final NotFoundException notFoundException -> this.handleNotFound(notFoundException, request);
                case final ConflictException conflictException -> this.handleConflictException(conflictException);
                case final AuthorizationDeniedException exec -> this.handleAuthorizationDeniedException(exec, request);
                case final AccessDeniedException exec -> this.handleAccessDeniedException(exec, request);
                default -> {
                    // Do nothing, continue checking the cause chain
                }
            }
            cause = cause.getCause();
        }
    }
}