package com.dev.gabriel.aerobook.api.controller;

import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.dev.gabriel.aerobook.domain.exception.FlightNotFoundException;
import com.dev.gabriel.aerobook.domain.exception.FlightSoldOutException;
import com.dev.gabriel.aerobook.domain.exception.PaymentDeclinedException;
import com.dev.gabriel.aerobook.domain.exception.ReservationNotFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ReservationNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleReservationNotFound(
            ReservationNotFoundException ex) {

        ProblemDetail pd =
                ProblemDetail.forStatusAndDetail(
                        HttpStatus.NOT_FOUND,
                        ex.getMessage());

        pd.setTitle("Reservation Not Found");

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(pd);
    }

    @ExceptionHandler(FlightNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleFlightNotFound(
            FlightNotFoundException ex) {

        ProblemDetail pd =
                ProblemDetail.forStatusAndDetail(
                        HttpStatus.NOT_FOUND,
                        ex.getMessage());

        pd.setTitle("Flight Not Found");

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(pd);
    }

    @ExceptionHandler({
            OptimisticLockingFailureException.class,
            FlightSoldOutException.class
    })
    public ResponseEntity<ProblemDetail> handleConflict(Exception ex) {

        ProblemDetail pd =
                ProblemDetail.forStatus(HttpStatus.CONFLICT);

        pd.setTitle("Conflict");

        pd.setDetail(
                "Os assentos esgotaram enquanto você finalizava a compra. Tente novamente.");

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(pd);
    }

    @ExceptionHandler(PaymentDeclinedException.class)
    public ResponseEntity<ProblemDetail> handlePaymentDeclined(
            PaymentDeclinedException ex) {

        ProblemDetail pd =
                ProblemDetail.forStatusAndDetail(
                        HttpStatus.UNPROCESSABLE_CONTENT,
                        ex.getMessage());

        pd.setTitle("Payment Declined");

        return ResponseEntity
                .status(HttpStatus.UNPROCESSABLE_CONTENT)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(pd);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        ProblemDetail pd =
                ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);

        pd.setTitle("Validation Error");

        pd.setDetail("Dados inválidos na requisição.");

        Map<String, String> errors =
                ex.getBindingResult()
                        .getFieldErrors()
                        .stream()
                        .collect(Collectors.toMap(
                                FieldError::getField,
                                FieldError::getDefaultMessage,
                                (a, b) -> a
                        ));

        pd.setProperty("errors", errors);

        return ResponseEntity
                .badRequest()
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(pd);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex,
            Object body,
            HttpHeaders headers,
            HttpStatusCode statusCode,
            WebRequest request) {

        if (body instanceof ProblemDetail pd) {

            return ResponseEntity
                    .status(statusCode)
                    .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                    .body(pd);
        }

        ProblemDetail pd =
                ProblemDetail.forStatus(statusCode);

        pd.setTitle("Internal Server Error");

        pd.setDetail(
                ex.getMessage() != null
                        ? ex.getMessage()
                        : "Erro interno inesperado.");

        return ResponseEntity
                .status(statusCode)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(pd);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleGeneralException(
            Exception ex) {

        ex.printStackTrace();

        ProblemDetail pd =
                ProblemDetail.forStatus(
                        HttpStatus.INTERNAL_SERVER_ERROR);

        pd.setTitle("Internal Server Error");

        pd.setDetail(
                ex.getMessage() != null
                        ? ex.getMessage()
                        : "Erro interno inesperado.");

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(pd);
    }
}