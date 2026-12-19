package rgb.lamp.pet.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.reactive.function.client.WebClientException;
import rgb.lamp.pet.dto.CustomExceptionDto;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(WebClientException.class)
    public ResponseEntity<CustomExceptionDto> handleCustomException(WebClientException e) {

        CustomExceptionDto errorResponse = new CustomExceptionDto(

                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                e.getMessage()
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<CustomExceptionDto> handleInvalidArgumentException(MethodArgumentNotValidException e) {

        Map<String,String> map = new HashMap<>();
        for(FieldError er : e.getBindingResult().getFieldErrors()){
            map.put(er.getField(), e.getMessage());
        }

        CustomExceptionDto errorResponse = new CustomExceptionDto(

                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                "validation error",
                map
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorResponse);

    }


}
