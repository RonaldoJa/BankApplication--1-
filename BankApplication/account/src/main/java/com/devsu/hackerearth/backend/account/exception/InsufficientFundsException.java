package com.devsu.hackerearth.backend.account.exception;

import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.HttpStatus;


@ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
public class InsufficientFundsException extends RuntimeException{
    public InsufficientFundsException() {
        super("Saldo no disponible");
    }
}
