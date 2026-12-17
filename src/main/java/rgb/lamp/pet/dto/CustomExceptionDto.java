package rgb.lamp.pet.dto;

import java.time.Instant;
import java.util.Map;

public record CustomExceptionDto(

        Instant dateTime,
        Integer status,
        String message,
        Map<String, String> validationErrorMap
) {
    public CustomExceptionDto(Instant dateTime, int status, String message){
        this(dateTime,status,message, null);
    }

}
