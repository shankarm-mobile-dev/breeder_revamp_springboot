package com.suguna.breeder_revamp.exception;

import com.suguna.breeder_revamp.dto.ResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseDto<Object>> handleAllExceptions(Exception ex) {
        ex.printStackTrace();
        String message = getRootErrorMessage(ex);

        ResponseDto<Object> responseDto = new ResponseDto<>();
        responseDto.setStatusCode(500);
        responseDto.setStatus("Failed");
        responseDto.setMessage(message);
        responseDto.setResult(null);

        return ResponseEntity.ok(responseDto);
    }

    public static String getRootErrorMessage(Throwable ex) {
        if (ex == null) {
            return "An unknown error occurred";
        }
        Throwable rootCause = ex;
        while (rootCause.getCause() != null && rootCause.getCause() != rootCause) {
            rootCause = rootCause.getCause();
        }
        String message = rootCause.getMessage();
        if (message == null || message.isBlank()) {
            message = ex.getMessage();
        }
        if (message == null || message.isBlank()) {
            message = ex.toString();
        }
        return message;
    }
}
