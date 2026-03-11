package com.Employees.Employees.Exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Validation Exception → 400 Bad Request
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity <String> handleValidationException(MethodArgumentNotValidException ex){

        String errormessage = "";

        for (FieldError error : ex.getBindingResult().getFieldErrors()){
            errormessage = error.getDefaultMessage();
            break;
        }
        return new ResponseEntity<>(errormessage , HttpStatus.BAD_REQUEST);
    }

    // Runtime Exception -> 500 Internal Server Error
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(RuntimeException ex){
        return new ResponseEntity<>(ex.getMessage() , HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // Generic Exception (Fallback) → 500 Internal Server Error
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGlobalException(Exception e){
        return new ResponseEntity<>("Somthing went wrong: " + e.getMessage() ,  HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
