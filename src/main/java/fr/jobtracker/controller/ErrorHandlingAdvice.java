package fr.jobtracker.controller;

import fr.jobtracker.service.NotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@ControllerAdvice
public class ErrorHandlingAdvice {

    static final String NOT_FOUND_MESSAGE = "La page demandée est introuvable.";
    static final String SERVER_ERROR_MESSAGE = "Une erreur inattendue est survenue. Veuillez réessayer.";

    private static final Logger log = LoggerFactory.getLogger(ErrorHandlingAdvice.class);

    @ExceptionHandler({NotFoundException.class, MethodArgumentTypeMismatchException.class})
    public String notFound(HttpServletRequest request, HttpServletResponse response, Model model) {
        return render(HttpStatus.NOT_FOUND, "error/404", NOT_FOUND_MESSAGE, request, response, model);
    }

    @ExceptionHandler(Exception.class)
    public String unexpected(Exception ex, HttpServletRequest request, HttpServletResponse response, Model model) {
        if (ex instanceof ErrorResponse errorResponse) {
            return frameworkError(errorResponse, request, response, model);
        }
        log.error("Unexpected error on {} {}", request.getMethod(), request.getRequestURI(), ex);
        return render(HttpStatus.INTERNAL_SERVER_ERROR, "error/500", SERVER_ERROR_MESSAGE, request, response, model);
    }

    private String frameworkError(ErrorResponse error, HttpServletRequest request,
                                  HttpServletResponse response, Model model) {
        HttpStatus status = HttpStatus.valueOf(error.getStatusCode().value());
        if (status == HttpStatus.NOT_FOUND) {
            return render(status, "error/404", NOT_FOUND_MESSAGE, request, response, model);
        }
        return render(status, "error/500", SERVER_ERROR_MESSAGE, request, response, model);
    }

    private String render(HttpStatus status, String pageView, String message, HttpServletRequest request,
                          HttpServletResponse response, Model model) {
        response.setStatus(status.value());
        model.addAttribute("message", message);
        return isHtmx(request) ? "error/fragments :: message" : pageView;
    }

    private static boolean isHtmx(HttpServletRequest request) {
        return request.getHeader("HX-Request") != null;
    }
}
