package com.jimas13.basket.application.exceptions;

public class BasketNotFoundException extends RuntimeException {

    public BasketNotFoundException(Long basketId) {
        super("Basket with ID " + basketId + " was not found");
    }
}