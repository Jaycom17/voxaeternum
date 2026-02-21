package com.jaycom.voiceplatform.infrastructure.output.errorController;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import com.jaycom.voiceplatform.infrastructure.output.errorController.exceptionsEstructure.ErrorCode;
import com.jaycom.voiceplatform.infrastructure.output.errorController.exceptionsEstructure.ErrorUtils;
import com.jaycom.voiceplatform.infrastructure.output.errorController.customExceptions.ErrorEntityExists;
import com.jaycom.voiceplatform.infrastructure.output.errorController.customExceptions.ErrorEntityNotExists;
import com.jaycom.voiceplatform.infrastructure.output.errorController.customExceptions.InternalError;
import com.jaycom.voiceplatform.infrastructure.output.errorController.exceptionsEstructure.Error;

@ControllerAdvice
public class RestApiExceptionHandler {
    @ExceptionHandler(Exception.class)
        public ResponseEntity<Error> handleGenericException(final HttpServletRequest req,
                        final Exception ex, final Locale locale) {
                final Error error = ErrorUtils
                                .crearError(ErrorCode.ERROR_GENERICO.getCode(),
                                                ErrorCode.ERROR_GENERICO.getMessage(),
                                                HttpStatus.INTERNAL_SERVER_ERROR.value())
                                .setUrl(req.getRequestURL().toString()).setMethod(req.getMethod());
                return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        @ExceptionHandler(ErrorEntityExists.class)
        public ResponseEntity<Error> handleGenericException(final HttpServletRequest req,
                        final ErrorEntityExists ex) {
                final Error error = ErrorUtils
                                .crearError(ErrorCode.ENTIDAD_YA_EXISTE.getCode(),
                                                String.format("%s, %s", ErrorCode.ENTIDAD_YA_EXISTE.getMessage(),
                                                                ex.getMessage()),
                                                HttpStatus.NOT_ACCEPTABLE.value())
                                .setUrl(req.getRequestURL().toString()).setMethod(req.getMethod());
                return new ResponseEntity<>(error, HttpStatus.NOT_ACCEPTABLE);
        }

        @ExceptionHandler(InternalError.class)
        public ResponseEntity<Error> handleGenericException(final HttpServletRequest req,
                        final InternalError ex, final Locale locale) {
                final Error error = ErrorUtils
                                .crearError(ErrorCode.VIOLACION_REGLA_DE_NEGOCIO.getCode(), ex.formatException(),
                                                HttpStatus.BAD_REQUEST.value())
                                .setUrl(req.getRequestURL().toString()).setMethod(req.getMethod());
                return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }

        @ExceptionHandler(ErrorEntityNotExists.class)
        public ResponseEntity<Error> handleGenericException(final HttpServletRequest req,
                        final ErrorEntityNotExists ex, final Locale locale) {
                final Error error = ErrorUtils
                                .crearError(ErrorCode.ENTIDAD_NO_ENCONTRADA.getCode(),
                                                String.format("%s, %s",
                                                                ErrorCode.ENTIDAD_NO_ENCONTRADA.getMessage(),
                                                                ex.getMessage()),
                                                HttpStatus.NOT_FOUND.value())
                                .setUrl(req.getRequestURL().toString()).setMethod(req.getMethod());
                return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
                System.out.println("Retornando respuesta con los errores identificados");
                Map<String, String> errores = new HashMap<>();
                ex.getBindingResult().getAllErrors().forEach((error) -> {
                        String campo = ((FieldError) error).getField();
                        String mensajeDeError = error.getDefaultMessage();
                        errores.put(campo, mensajeDeError);
                });

                return new ResponseEntity<Map<String, String>>(errores, HttpStatus.BAD_REQUEST);
        }

        @ResponseStatus(HttpStatus.BAD_REQUEST)
        @ExceptionHandler(ConstraintViolationException.class)
        ResponseEntity<String> handleConstraintViolationException(ConstraintViolationException e) {
                return new ResponseEntity<>(e.getMessage(),
                                HttpStatus.BAD_REQUEST);
        }
}
