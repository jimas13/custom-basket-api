package com.jimas13.basket.domain.exceptions;

public class InvalidQuantityException extends RuntimeException {

    public InvalidQuantityException() {
        super("Quantity must be greater than zero");
    }
}