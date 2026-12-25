package com.doj0.e_commerce_api.common.exception;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.doj0.e_commerce_api.common.dto.response.ErrorResponse;
import com.doj0.e_commerce_api.common.exception.custom.BusinessRuleException;
import com.doj0.e_commerce_api.common.exception.custom.ConflictException;
import com.doj0.e_commerce_api.common.exception.custom.ResourceNotFoundException;
import com.doj0.e_commerce_api.common.exception.custom.auth.InvalidCredentialsException;
import com.doj0.e_commerce_api.common.exception.custom.auth.InvalidTokenException;
import com.doj0.e_commerce_api.common.exception.custom.order.OrderAccessDeniedException;
import com.doj0.e_commerce_api.common.exception.custom.user.UserDisabledException;
import com.doj0.e_commerce_api.common.exception.db.DatabaseExceptionTranslator;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;

@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final DatabaseExceptionTranslator dbExTranslator;


    // Custom Exception Handlers

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(
        ResourceNotFoundException ex,
        HttpServletRequest req
    ) {
        return sendErrorRes(
            ex,
            HttpStatus.NOT_FOUND,
            req,
            null
        );
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponse> handleConflict(
        ConflictException ex,
        HttpServletRequest req
    ) {
        return sendErrorRes(
            ex,
            HttpStatus.CONFLICT,
            req,
            null
        );
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ErrorResponse> handleBusinessRule(
        BusinessRuleException ex,
        HttpServletRequest req
    ) {
        return sendErrorRes(
            ex,
            HttpStatus.BAD_REQUEST,
            req,
            null
        );
    }

    @ExceptionHandler({InvalidCredentialsException.class, InvalidTokenException.class})
    public ResponseEntity<ErrorResponse> handleUnauthorized(
        BusinessRuleException ex,
        HttpServletRequest req
    ) {
        return sendErrorRes(
            ex,
            HttpStatus.UNAUTHORIZED,
            req,
            null
        );
    }

    @ExceptionHandler({UserDisabledException.class, OrderAccessDeniedException.class, AccessDeniedException.class})
    public ResponseEntity<ErrorResponse> handleForbidden(
        Exception ex,
        HttpServletRequest req
    ) {
        return sendErrorRes(
            ex,
            HttpStatus.FORBIDDEN,
            req,
            null
        );
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthentication(
        AuthenticationException ex,
        HttpServletRequest req
    ) {
        return sendErrorRes(
            ex,
            HttpStatus.UNAUTHORIZED,
            req,
            null
        );
    }


    // Database Exception Handler

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDatabaseExceptions(
        DataIntegrityViolationException ex,
        HttpServletRequest req
    ) {
        RuntimeException translated = dbExTranslator.translate(ex);

        return sendErrorRes(
            translated,
            resolveStatus(translated),
            req,
            null
        );
    }


    // Validation Exception Handlers

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
        MethodArgumentNotValidException ex,
        HttpServletRequest req
    ) {

        Map<String, String> fieldErrors = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .collect(Collectors.toMap(
                FieldError::getField,
                FieldError::getDefaultMessage,
                (existing, replacment) -> existing
            ));

        return sendErrorRes(
            ex,
            HttpStatus.BAD_REQUEST,
            req,
            fieldErrors
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
        ConstraintViolationException ex,
        HttpServletRequest req
    ) {

        Map<String, String> fieldErrors = ex.getConstraintViolations()
            .stream()
            .collect(Collectors.toMap(
                violation -> violation.getPropertyPath().toString(),
                ConstraintViolation::getMessage,
                (existing, replacment) -> existing
            ));

        return sendErrorRes(
            ex,
            HttpStatus.BAD_REQUEST,
            req,
            fieldErrors
        );
    }


    // Request Exception Handlers

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableMessage(
        HttpMessageNotReadableException ex,
        HttpServletRequest req
    ) {
        return sendErrorRes(
            ex,
            HttpStatus.BAD_REQUEST,
            req,
            null
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
        MethodArgumentTypeMismatchException ex,
        HttpServletRequest req
    ) {
        return sendErrorRes(
            ex,
            HttpStatus.BAD_REQUEST,
            req,
            null
        );
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParameter(
        MissingServletRequestParameterException ex,
        HttpServletRequest req
    ) {
        return sendErrorRes(
            ex,
            HttpStatus.BAD_REQUEST,
            req,
            null
        );
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(
        HttpRequestMethodNotSupportedException ex,
        HttpServletRequest req
    ) {
        return sendErrorRes(
            ex,
            HttpStatus.METHOD_NOT_ALLOWED,
            req,
            null
        );
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaTypeNotSupported(
        HttpMediaTypeNotSupportedException ex,
        HttpServletRequest req
    ) {
        return sendErrorRes(
            ex,
            HttpStatus.UNSUPPORTED_MEDIA_TYPE,
            req,
            null
        );
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFound(
        NoResourceFoundException ex,
        HttpServletRequest req
    ) {
        return sendErrorRes(
            ex,
            HttpStatus.NOT_FOUND,
            req,
            null
        );
    }


    // Fallback Exception Handler

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedException(
        Exception ex,
        HttpServletRequest req
    ) {
        return sendErrorRes(
            new RuntimeException("An unexpected error occurred"),
            HttpStatus.INTERNAL_SERVER_ERROR,
            req,
            null
        );
    }


    // Helper

    private HttpStatus resolveStatus(Exception ex) {
        if (ex instanceof ResourceNotFoundException) {
            return HttpStatus.NOT_FOUND;
        }
        if (ex instanceof ConflictException) {
            return HttpStatus.CONFLICT;
        }
        return HttpStatus.BAD_REQUEST;
    }

    private ResponseEntity<ErrorResponse> sendErrorRes(
        Exception ex,
        HttpStatus status,
        HttpServletRequest req,
        Map<String, String> fieldErrors
    ) {

        return ResponseEntity.status(status).body(
            new ErrorResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                ex.getMessage(),
                fieldErrors
            )
        );
    }
}
