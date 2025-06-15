package be.kdg.prog5.hcs.utils;

import be.kdg.prog5.hcs.controller.ErrorHandler;
import be.kdg.prog5.hcs.webapi.dto.ValidationErrorDto;
import jakarta.servlet.http.HttpServletRequest;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.servlet.ModelAndView;

import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * Factory class to create error responses for both API and web requests.
 */
@Component
@NoArgsConstructor
public class ErrorResponseFactory {
    /**
     * @param request the HttpServletRequest to check if the request is an API request
     * @return true if the request is an API request, false otherwise
     */
    private boolean isApi(final HttpServletRequest request) {
        // Check if the request URI starts with "/api"
        return request.getRequestURI().startsWith("/api");
    }

    /**
     * @param cause the cause of the exception
     * @return the details of the exception's cause
     */
    private String getErrorCauseMessage(final Throwable cause) {
        return cause != null ? cause.toString() : "No more details available";
    }

    /**
     * @param status httpStatus number
     * @return view to use in case of that error
     */
    private String getViewName(final HttpStatus status) {
        return switch (status) {
            case NOT_FOUND -> "not-found";
            case FORBIDDEN -> "access-denied";
            default -> "error"; // Default view for other statuses
        };
    }

    /**
     * @param status    httpStatus number
     * @param exception exception
     * @return Error's ModelAndView
     */
    private ModelAndView createErrorModelAndView(final HttpStatus status, final Exception exception) {
        final ModelAndView modelAndView = new ModelAndView(this.getViewName(status));
        modelAndView.setStatus(status);
        modelAndView.addObject("message", exception.getMessage());
        modelAndView.addObject("errorCause", getErrorCauseMessage(exception.getCause()));

        // Capture the stack trace as a string
        final StringWriter writer = new StringWriter();
        exception.printStackTrace(new PrintWriter(writer));
        modelAndView.addObject("stackTrace", writer.toString());

        // return the ModelAndView object
        return modelAndView;
    }

    /**
     * @param status    httpStatus
     * @param exception exception
     * @return error's ResponseEntity
     */
    public ResponseEntity<ErrorHandler.ErrorDto> createErrorResponseEntity(final HttpStatus status, final Exception exception) {
        return ResponseEntity.status(status).body(new ErrorHandler.ErrorDto(exception.getMessage()));
    }

    /**
     * @param status    httpStatus of the error
     * @param exception exception
     * @param request   request
     * @return return error ResponseEntity or ModelAndView
     */
    public Object handleException(final HttpStatus status, final Exception exception, final HttpServletRequest request) {
        final Object body;
        if (this.isApi(request)) {
            body = this.createErrorResponseEntity(status, exception);
        } else {
            body = this.createErrorModelAndView(status, exception);
        }
        return body;
    }

    /**
     * Method to create a ResponseEntity containing validation errors.
     *
     * @param exception the MethodArgumentNotValidException that was thrown
     * @return a ResponseEntity with the validation errors
     */
    public ResponseEntity<ValidationErrorDto> createValidationErrorsResponseEntity(final MethodArgumentNotValidException exception) {
        final ValidationErrorDto errorDto = new ValidationErrorDto();
        exception.getBindingResult().getFieldErrors().forEach(fieldError ->
                errorDto.addError(fieldError.getField(), fieldError.getDefaultMessage())
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDto);
    }
}
