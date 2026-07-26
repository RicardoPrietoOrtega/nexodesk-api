package com.ricardoprieto.nexodesk.compartido.infraestructura.web;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.http.converter.HttpMessageNotReadableException;

/**
 * Convierte las excepciones de la aplicación en respuestas HTTP uniformes.
 */
@RestControllerAdvice
public class ManejadorGlobalExcepciones
        extends ResponseEntityExceptionHandler {

    private static final String CREDENCIALES_INVALIDAS = "Las credenciales proporcionadas no son válidas";

    /**
     * Oculta la causa concreta del fallo de autenticación.
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ProblemDetail> manejarAutenticacion(
            AuthenticationException exception) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                CREDENCIALES_INVALIDAS);

        problema.setTitle("Credenciales inválidas");

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(problema);
    }

    /**
     * Devuelve los errores de validación organizados por campo.
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        Map<String, String> errores = new LinkedHashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error -> errores.putIfAbsent(
                        error.getField(),
                        Objects.requireNonNullElse(
                                error.getDefaultMessage(),
                                "El valor proporcionado no es válido")));

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "La solicitud contiene datos inválidos");

        problema.setTitle("Solicitud inválida");
        problema.setProperty("errores", errores);

        return handleExceptionInternal(
                exception,
                problema,
                headers,
                HttpStatus.BAD_REQUEST,
                request);
    }

    /**
     * Maneja cuerpos JSON ausentes o que no pueden interpretarse.
     */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "El cuerpo de la solicitud no es válido");

        problema.setTitle("Solicitud inválida");

        return handleExceptionInternal(
                exception,
                problema,
                headers,
                HttpStatus.BAD_REQUEST,
                request);
    }
}
