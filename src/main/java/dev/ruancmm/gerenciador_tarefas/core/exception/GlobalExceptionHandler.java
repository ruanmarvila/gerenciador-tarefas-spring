package dev.ruancmm.gerenciador_tarefas.core.exception;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final Clock clock;

    public GlobalExceptionHandler(Clock clock) {
        this.clock = clock;
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handlerBusinessException(BusinessException ex) {
        ErrorResponse exception = new ErrorResponse(
            LocalDateTime.now(clock), ex.getStatus().value(), ex.getMessage()
        );
        return ResponseEntity.status(ex.getStatus()).body(exception);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handlerValidationException(MethodArgumentNotValidException ex) {
        ErrorResponse exception = new ErrorResponse(
            LocalDateTime.now(clock), 
            HttpStatus.UNPROCESSABLE_CONTENT.value(), 
            ex.getAllErrors().get(0).getDefaultMessage()
        );
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(exception);
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ErrorResponse> handlerInvalidSort(PropertyReferenceException ex) {
        ErrorResponse exception = new ErrorResponse(
            LocalDateTime.now(clock),
            HttpStatus.BAD_REQUEST.value(),
            ex.getPropertyName()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exception);
    }
}
