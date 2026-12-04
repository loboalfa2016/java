package com.reto.productos.infrastructure.web.exception;


import com.reto.productos.domain.exception.ProductoNoEncontradoException;
import com.reto.productos.domain.exception.ReglaNegocioException;
import java.time.LocalDateTime;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProductoNoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> handleNoEncontrado(ProductoNoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
              "timestamp", LocalDateTime.now().toString(),
              "status", HttpStatus.NOT_FOUND.value(),
              "error", "Not Found",
              "message", ex.getMessage()
        ));
    }

    @ExceptionHandler({ReglaNegocioException.class, IllegalArgumentException.class})
    public ResponseEntity<Map<String, Object>> handleReglaNegocio(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
              "timestamp", LocalDateTime.now().toString(),
              "status", HttpStatus.BAD_REQUEST.value(),
              "error", "Bad Request",
              "message", ex.getMessage()
        ));
    }
}
