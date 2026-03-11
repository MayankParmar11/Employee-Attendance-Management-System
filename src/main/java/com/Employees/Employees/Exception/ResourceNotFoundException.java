package com.Employees.Employees.Exception;

import jakarta.validation.constraints.NotNull;

public class ResourceNotFoundException extends RuntimeException{

    public ResourceNotFoundException(String message){
        super(message);
    }

    public ResourceNotFoundException(String user, String id, @NotNull(message = "User Id Must be Required") long l) {
    }
}
