package com.caliper.risk.customer.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidCustomerSortException extends RuntimeException {

    public InvalidCustomerSortException(String message) {
        super(message);
    }
}
