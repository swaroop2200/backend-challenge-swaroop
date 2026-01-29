package com.tooltime.invoicing.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class TotalAmountMismatchException extends RuntimeException {
    public TotalAmountMismatchException() {
        super("totalAmount does not match sum of positions");
    }
}
