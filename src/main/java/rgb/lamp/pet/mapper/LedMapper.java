package rgb.lamp.pet.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import rgb.lamp.pet.dto.LampDto;
import rgb.lamp.pet.dto.LampModeResponse;
import rgb.lamp.pet.model.LampEntity;
import rgb.lamp.pet.model.LampModeEntity;

import java.util.List;

@Mapper(componentModel = "spring")
public interface LedMapper {


    LampDto lampToDto(LampEntity lampEntity);

     @Mapping(target = "lamp1", expression = "java(lampToDto(entity.getLampEntityList().get(0)))")
    @Mapping(target = "lamp2", expression = "java(lampToDto(entity.getLampEntityList().get(1)))")
    LampModeResponse toResponse(LampModeEntity entity);

    List<LampModeResponse> toResponseList(List<LampModeEntity> entities);

}
