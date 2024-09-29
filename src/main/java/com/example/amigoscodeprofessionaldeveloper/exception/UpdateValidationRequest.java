package com.example.amigoscodeprofessionaldeveloper.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class UpdateValidationRequest extends RuntimeException{
    public UpdateValidationRequest(String message) {super(message);}
}
