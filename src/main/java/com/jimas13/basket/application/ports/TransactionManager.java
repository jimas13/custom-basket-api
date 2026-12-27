package com.jimas13.basket.application.ports;

import java.util.function.Supplier;

public interface TransactionManager {

    <T> T execute(Supplier<T> operation);
}