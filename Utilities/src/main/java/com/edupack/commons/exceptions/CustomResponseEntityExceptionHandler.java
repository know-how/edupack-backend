package com.edupack.commons.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDate;
import java.util.Date;
import java.util.Date;
import java.util.NoSuchElementException;

@ControllerAdvice(annotations = {RestController.class, Controller.class})
//@ConditionalOnProperty(value = "hobbstech.commons.default-exception-resolver.enabled",
//        havingValue = "true", matchIfMissing = false)
public class CustomResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {

//    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
//    public final ResponseEntity<ErrorMessage> handleAccessDeniedException(org.springframework.security.access.AccessDeniedException ex, WebRequest request) {
//        ErrorMessage errorDetails = new ErrorMessage(LocalDate.now()(), ex.getMessage(), request.getDescription(false), ex.getClass().getName());
//        ex.printStackTrace();
//        return new ResponseEntity<>(errorDetails, HttpStatus.FORBIDDEN);
//    }

    @ExceptionHandler(AccessDeniedException.class)
    public final ResponseEntity<ErrorMessage> handleAccessDeniedException(AccessDeniedException ex, WebRequest request) {
        ErrorMessage errorDetails = new ErrorMessage(LocalDate.now(), ex.getMessage(), request.getDescription(false), ex.getClass().getName());
        ex.printStackTrace();
        return new ResponseEntity<>(errorDetails, HttpStatus.FORBIDDEN);
    }

    /**
     * Method-security denials (@PreAuthorize role guards) throw Spring Security's
     * AccessDeniedException, not the app's own — surface them as 403 Forbidden
     * instead of falling through to the 500 catch-all.
     */
    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public final ResponseEntity<ErrorMessage> handleSpringAccessDeniedException(
            org.springframework.security.access.AccessDeniedException ex, WebRequest request) {
        ErrorMessage errorDetails = new ErrorMessage(LocalDate.now(), ex.getMessage(), request.getDescription(false), ex.getClass().getName());
        return new ResponseEntity<>(errorDetails, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(InvalidRequestException.class)
    public final ResponseEntity<ErrorMessage> handleInvalidRequestException(InvalidRequestException ex, WebRequest request) {
        ErrorMessage errorDetails = new ErrorMessage(LocalDate.now(), ex.getMessage(), request.getDescription(false), ex.getClass().getName());
        ex.printStackTrace();
        return new ResponseEntity<>(errorDetails, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(RecordNotFoundException.class)
    public final ResponseEntity<ErrorMessage> handleRecordNotFoundException(RecordNotFoundException ex, WebRequest request) {
        ErrorMessage errorDetails = new ErrorMessage(LocalDate.now(), ex.getMessage(), request.getDescription(false), ex.getClass().getName());
        ex.printStackTrace();
        return new ResponseEntity<>(errorDetails, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(NoSuchElementException.class)
    public final ResponseEntity<ErrorMessage> handleNoSuchElementException(NoSuchElementException ex, WebRequest request) {
        ErrorMessage errorDetails = new ErrorMessage(LocalDate.now(), ex.getMessage(), request.getDescription(false), ex.getClass().getName());
        ex.printStackTrace();
        return new ResponseEntity<>(errorDetails, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(IllegalAccessException.class)
    public final ResponseEntity<ErrorMessage> handleIllegalAccessException(IllegalAccessException ex, WebRequest request) {
        ErrorMessage errorDetails = new ErrorMessage(LocalDate.now(), ex.getMessage(), request.getDescription(false), ex.getClass().getName());
        ex.printStackTrace();
        return new ResponseEntity<>(errorDetails, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(IllegalOperationException.class)
    public final ResponseEntity<ErrorMessage> handleIllegalOperationException(IllegalOperationException ex, WebRequest request) {
        ErrorMessage errorDetails = new ErrorMessage(LocalDate.now(), ex.getMessage(), request.getDescription(false), ex.getClass().getName());
        ex.printStackTrace();
        return new ResponseEntity<>(errorDetails, HttpStatus.NOT_ACCEPTABLE);
    }

    /**
     * Business-rule violations (state-machine guards, duplicate checks, invalid
     * enum values) are thrown as IllegalArgumentException across modules;
     * surface them as 400 Bad Request instead of falling through to the 500
     * catch-all.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public final ResponseEntity<ErrorMessage> handleIllegalArgumentException(IllegalArgumentException ex, WebRequest request) {
        ErrorMessage errorDetails = new ErrorMessage(LocalDate.now(), ex.getMessage(), request.getDescription(false), ex.getClass().getName());
        return new ResponseEntity<>(errorDetails, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NullPointerException.class)
    public final ResponseEntity<ErrorMessage> handleIllegalOperationException(NullPointerException ex, WebRequest request) {
        ErrorMessage errorDetails = new ErrorMessage(LocalDate.now(), ex.getMessage(), request.getDescription(false), ex.getClass().getName());
        ex.printStackTrace();
        return new ResponseEntity<>(errorDetails, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(Exception.class)
    public final ResponseEntity<ErrorMessage> handleIException(Exception ex, WebRequest request) {
        ErrorMessage errorDetails = new ErrorMessage(LocalDate.now(), ex.getMessage(), request.getDescription(false), ex.getClass().getName());
        ex.printStackTrace();
        return new ResponseEntity<>(errorDetails, HttpStatus.INTERNAL_SERVER_ERROR);
    }

}
