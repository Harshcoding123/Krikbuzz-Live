package com.krikbuzz.exception;

import com.krikbuzz.dto.Dtos.ErrorResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handle(ApiException ex){
        return ResponseEntity.status(ex.getStatus()).body(new ErrorResponse("request_error", ex.getMessage()));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> invalid(MethodArgumentNotValidException ex){
        return ResponseEntity.badRequest().body(new ErrorResponse("validation_error","Invalid request"));
    }
}
