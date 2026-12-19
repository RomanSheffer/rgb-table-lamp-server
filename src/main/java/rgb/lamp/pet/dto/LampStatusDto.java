package rgb.lamp.pet.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LampStatusDto(

        LampDto lamp1,
        LampDto lamp2,
        boolean isActive,
        boolean isWorking
) {
}
