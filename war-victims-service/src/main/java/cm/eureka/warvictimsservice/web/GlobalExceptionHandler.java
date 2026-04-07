package cm.eureka.warvictimsservice.web;

import cm.eureka.warvictimsservice.helper.HttpResponse;
import org.apache.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<HttpResponse> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(err -> errors.put(err.getField(), err.getDefaultMessage()));

        return ResponseEntity.badRequest().body(
                HttpResponse.builder()
                        .timeStamp(LocalDateTime.now().toString())
                        .message("Validation failed")
                        .data(Map.of("errors", errors))
                        .statusCode(HttpStatus.SC_BAD_REQUEST)
                        .build()
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<HttpResponse> handleGenericException(Exception ex) {
        return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).body(
                HttpResponse.builder()
                        .timeStamp(LocalDateTime.now().toString())
                        .message(ex.getMessage())
                        .statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                        .build()
        );
    }
}

