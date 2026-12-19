package rgb.lamp.pet.exceptions;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class WebClientException extends RuntimeException {
    private final HttpStatus status;

    public WebClientException(String message, Throwable cause, HttpStatus status) {
        super(message, cause);
        this.status = status;
    }
}