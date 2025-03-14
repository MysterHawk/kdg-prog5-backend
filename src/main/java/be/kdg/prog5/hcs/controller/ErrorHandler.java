package be.kdg.prog5.hcs.controller;


import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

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
    private record ErrorDto(String message) {
    }
}
