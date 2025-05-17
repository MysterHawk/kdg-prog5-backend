package be.kdg.prog5.hcs.controller;


import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.domain.exception.UsernameExistsException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<ValidationErrorDto> handleValidationException(MethodArgumentNotValidException ex) {
        ValidationErrorDto errorDto = new ValidationErrorDto();
        ex.getBindingResult().getFieldErrors().forEach(fieldError ->
                errorDto.addError(fieldError.getField(), fieldError.getDefaultMessage())
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDto);
    }

    private record ErrorDto(String message) {
    }

    @ExceptionHandler(UsernameExistsException.class)
    public ResponseEntity<String> handleUsernameExistsException(UsernameExistsException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.CONFLICT); // 409
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleGeneralError(Exception e) {
        ModelAndView modelAndView = new ModelAndView("error"); // your error.html view

        // Pass useful error details
        modelAndView.addObject("errorMessage", e.getMessage());
        modelAndView.addObject("errorCause", e.getCause() != null ? e.getCause().toString() : "No cause available");

        // Optional: convert stack trace to string
        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        modelAndView.addObject("stackTrace", sw.toString());

        return modelAndView;
    }

    @Getter
    public static class ValidationErrorDto {
        private final Map<String, String> errors = new HashMap<>();

        public void addError(String field, String message) {
            errors.put(field, message);
        }
    }
}
