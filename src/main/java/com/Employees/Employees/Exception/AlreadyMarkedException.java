package com.Employees.Employees.Exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class AlreadyMarkedException extends RuntimeException {  // ← RuntimeException
    public AlreadyMarkedException(String message) {
        super(message);
    }
}
