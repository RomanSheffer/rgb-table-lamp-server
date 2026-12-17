package rgb.lamp.pet.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rgb.lamp.pet.dto.LampModeResponse;
import rgb.lamp.pet.dto.LampStatusDto;
import rgb.lamp.pet.mapper.LedMapper;
import rgb.lamp.pet.model.LampEntity;
import rgb.lamp.pet.model.LampModeEntity;
import rgb.lamp.pet.repository.LampModeRepository;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LampService {

    private final LampModeRepository lampModeRepository;

    private final LedMapper ledMapper;


    @Transactional
    public void saveLampMode(LampStatusDto lampStatusDto){

        log.info("LampService сохранение режима - saveLampMode");
        LampEntity lamp1 = new LampEntity();
        lamp1.setRed(lampStatusDto.lamp1().red());
        lamp1.setGreen(lampStatusDto.lamp1().green());
        lamp1.setBlue(lampStatusDto.lamp1().blue());
        lamp1.setFadeMs(lampStatusDto.lamp1().fadeMs());

        LampEntity lamp2 = new LampEntity();
        lamp2.setRed(lampStatusDto.lamp2().red());
        lamp2.setGreen(lampStatusDto.lamp2().green());
        lamp2.setBlue(lampStatusDto.lamp2().blue());
        lamp2.setFadeMs(lampStatusDto.lamp2().fadeMs());

        LampModeEntity modeEntity = new LampModeEntity();
        modeEntity.getLampEntityList().add(lamp1);
        modeEntity.getLampEntityList().add(lamp2);
        lamp1.setLampModeEntity(modeEntity);
        lamp2.setLampModeEntity(modeEntity);

        lampModeRepository.save(modeEntity);

    }

    @Transactional(readOnly = true)
    public List<LampModeResponse> loadLampModes(){

        log.info("LampService загрузка всех режимов - loadLampModes");

        return ledMapper.toResponseList(lampModeRepository.findAllForWithLamps());

    }
    @Transactional
    public void removeMode(Long id){

        log.info("LampService удаление режима по id {} - removeMode", id);

        lampModeRepository.deleteById(id);

    }

}
