package fr.jobtracker.controller;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import fr.jobtracker.domain.ApplicationStatus;
import fr.jobtracker.dto.ApiError;
import fr.jobtracker.dto.StatusChangeRequest;
import fr.jobtracker.service.BusinessRuleException;
import fr.jobtracker.service.FieldRuleException;
import fr.jobtracker.service.NotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class ApiExceptionHandler {

    static final String NOT_FOUND = "Ressource introuvable.";
    static final String SERVER_ERROR = "Une erreur inattendue est survenue.";
    static final String BAD_REQUEST = "Requête invalide.";
    static final String INVALID_FORM = "Le formulaire contient des erreurs.";
    static final String INVALID_VALUE = "Valeur invalide.";
    static final String INVALID_STATUS = "Statut invalide.";

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @InitBinder
    public void trimStrings(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> invalidBody(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(FieldError::getField, ApiExceptionHandler::messageOf,
                        (first, second) -> first, LinkedHashMap::new));
        String message = ex.getTarget() instanceof StatusChangeRequest ? INVALID_STATUS : INVALID_FORM;
        return respond(HttpStatus.UNPROCESSABLE_ENTITY, new ApiError(message, fieldErrors));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> unreadableBody(HttpMessageNotReadableException ex) {
        if (ex.getCause() instanceof InvalidFormatException invalid
                && invalid.getTargetType() != null && invalid.getTargetType().isEnum()) {
            String message = invalid.getTargetType() == ApplicationStatus.class ? INVALID_STATUS : INVALID_FORM;
            return respond(HttpStatus.UNPROCESSABLE_ENTITY,
                    new ApiError(message, Map.of(fieldPath(invalid), INVALID_VALUE)));
        }
        return respond(HttpStatus.BAD_REQUEST, ApiError.of(BAD_REQUEST));
    }

    @ExceptionHandler(FieldRuleException.class)
    public ResponseEntity<ApiError> fieldRule(FieldRuleException ex) {
        return respond(HttpStatus.UNPROCESSABLE_ENTITY,
                new ApiError(INVALID_FORM, Map.of(ex.field(), ex.getMessage())));
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ApiError> businessRule(BusinessRuleException ex) {
        return respond(HttpStatus.UNPROCESSABLE_ENTITY, ApiError.of(ex.getMessage()));
    }

    @ExceptionHandler({NotFoundException.class, NoResourceFoundException.class})
    public ResponseEntity<ApiError> notFound() {
        return respond(HttpStatus.NOT_FOUND, ApiError.of(NOT_FOUND));
    }

    @ExceptionHandler(TypeMismatchException.class)
    public ResponseEntity<ApiError> typeMismatch() {
        return respond(HttpStatus.BAD_REQUEST, ApiError.of(BAD_REQUEST));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> unexpected(Exception ex, HttpServletRequest request) {
        if (ex instanceof ErrorResponse framework && framework.getStatusCode().is4xxClientError()) {
            return respond(framework.getStatusCode(), ApiError.of(BAD_REQUEST));
        }
        log.error("Unexpected error on {} {}", request.getMethod(), request.getRequestURI(), ex);
        return respond(HttpStatus.INTERNAL_SERVER_ERROR, ApiError.of(SERVER_ERROR));
    }

    private static ResponseEntity<ApiError> respond(HttpStatusCode status, ApiError body) {
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON).body(body);
    }

    private static String messageOf(FieldError error) {
        return error.isBindingFailure() ? INVALID_VALUE : error.getDefaultMessage();
    }

    private static String fieldPath(JsonMappingException ex) {
        return ex.getPath().stream()
                .map(ref -> ref.getFieldName() != null ? ref.getFieldName() : String.valueOf(ref.getIndex()))
                .collect(Collectors.joining("."));
    }
}
