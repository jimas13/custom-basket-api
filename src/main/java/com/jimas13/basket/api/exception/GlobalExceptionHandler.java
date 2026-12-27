package com.jimas13.basket.api.exception;

import com.jimas13.basket.application.exceptions.BasketNotFoundException;
import com.jimas13.basket.application.exceptions.ProductNotFoundException;
import com.jimas13.basket.domain.exceptions.InvalidQuantityException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BasketNotFoundException.class)
    public ProblemDetail handleBasketNotFound(
            BasketNotFoundException exception) {

        return createProblem(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ProblemDetail handleProductNotFound(
            ProductNotFoundException exception) {

        return createProblem(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );
    }

    @ExceptionHandler(InvalidQuantityException.class)
    public ProblemDetail handleInvalidQuantity(
            InvalidQuantityException exception) {

        return createProblem(
                HttpStatus.BAD_REQUEST,
                exception.getMessage()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationErrors(
            MethodArgumentNotValidException exception) {

        var problem = createProblem(
                HttpStatus.BAD_REQUEST,
                "One or more validation errors occurred"
        );

        var errors = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();

        problem.setProperty("errors", errors);

        return problem;
    }

    private ProblemDetail createProblem(
            HttpStatus status,
            String detail) {

        var problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(status.getReasonPhrase());

        return problem;
    }
}