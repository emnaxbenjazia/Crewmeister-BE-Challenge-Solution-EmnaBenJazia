package com.crewmeister.cmcodingchallenge.exception;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolationException;
import java.util.Locale;

@ControllerAdvice
public class GlobalExceptionHandler {

    @Autowired
    private MessageSource messageSource;

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiError> handleBadRequest(BadRequestException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), req);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(NotFoundException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), req);
    }

    @ExceptionHandler({
            ConstraintViolationException.class,
            MethodArgumentNotValidException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class
    })
    public ResponseEntity<ApiError> handleValidation(Exception ex, HttpServletRequest req) {
        String msg;

        if (ex instanceof MissingServletRequestParameterException) {
            MissingServletRequestParameterException m = (MissingServletRequestParameterException) ex;
            if ("amount".equalsIgnoreCase(m.getParameterName())) {
                msg = messageSource.getMessage("error.amount.invalid", null, Locale.ENGLISH);
            } else {
                msg = messageSource.getMessage("error.currency.invalid", null, Locale.ENGLISH);
            }
        } else if (ex instanceof MethodArgumentTypeMismatchException) {
            MethodArgumentTypeMismatchException m = (MethodArgumentTypeMismatchException) ex;
            if ("amount".equalsIgnoreCase(m.getName())) {
                msg = messageSource.getMessage("error.amount.invalid", null, Locale.ENGLISH);
            } else if ("date".equalsIgnoreCase(m.getName())) {
                msg = messageSource.getMessage("error.date.invalid", null, Locale.ENGLISH);
            } else {
                msg = messageSource.getMessage("error.currency.invalid", null, Locale.ENGLISH);
            }
        } else {
            msg = messageSource.getMessage("error.currency.invalid", null, Locale.ENGLISH);
        }

        return build(HttpStatus.BAD_REQUEST, msg, req);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneral(Exception ex, HttpServletRequest req) {
        String msg = messageSource.getMessage("error.internal", null, Locale.ENGLISH);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, msg, req);
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String message, HttpServletRequest req) {
        ApiError error = new ApiError(status.value(), status.getReasonPhrase(), message, req.getRequestURI());
        return ResponseEntity.status(status).body(error);
    }
}
