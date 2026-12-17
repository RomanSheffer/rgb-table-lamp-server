package rgb.lamp.pet.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Builder;
import org.hibernate.validator.constraints.Range;


@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record LampDto (


    @JsonProperty("r")
    @Range(min = 0, max = 255, message = "Цвет должен быть в диапазоне от 0 до 255")
    @Schema(name = "r", description = "Интенсивность красного цвета", example = "255")
     int red,

    @JsonProperty("g")
    @Range(min = 0, max = 255, message = "Цвет должен быть в диапазоне от 0 до 255")
    @Schema(name = "g", description = "Интенсивность зелёного цвета", example = "120")
     int green,

    @JsonProperty("b")
    @Range(min = 0, max = 255, message = "Цвет должен быть в диапазоне от 0 до 255")
    @Schema(name = "b", description = "Интенсивность синего цвета ", example = "0")
     int blue,

    @JsonProperty("fadeMs")
    @Min(value = 0, message = "Время перехода не может быть отрицательным")
    @Max(value = 10000, message = "Время перехода не должно превышать 10 секунд")
    @Schema(name = "fadeMs", description = "Длительность плавного перехода в мс (0 — мгновенно)", example = "800")
    Long fadeMs

    ){
    }
