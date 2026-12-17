package rgb.lamp.pet.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import rgb.lamp.pet.dto.LampDto;
import rgb.lamp.pet.dto.LampModeResponse;
import rgb.lamp.pet.dto.LampStatusDto;
import rgb.lamp.pet.mapper.LedMapper;
import rgb.lamp.pet.model.LampEntity;
import rgb.lamp.pet.model.LampModeEntity;
import rgb.lamp.pet.repository.LampModeRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.groups.Tuple.tuple;

@ExtendWith(MockitoExtension.class)
class LampServiceTest {

        @Mock
        private LampModeRepository lampModeRepository;

        @Spy
        private LedMapper ledMapper = Mappers.getMapper(LedMapper.class);

        @InjectMocks
        private LampService lampService;

    @Test
    @DisplayName("Сохранение нового режима с двумя лампами")
    void ifSaveLampMode_thenSaveEntityWithTwoLamps() {
        LampDto lamp1 = new LampDto(100, 150, 200, 500L);
        LampDto lamp2 = new LampDto(10, 20, 30, 1200L);
        LampStatusDto request = new LampStatusDto(lamp1, lamp2, true, true);

        lampService.saveLampMode(request);

        ArgumentCaptor<LampModeEntity> captor = ArgumentCaptor.forClass(LampModeEntity.class);
        Mockito.verify(lampModeRepository).save(captor.capture());

        LampModeEntity savedMode = captor.getValue();
        assertThat(savedMode.getLampEntityList())
                .hasSize(2)
                .allSatisfy(lamp -> assertThat(lamp.getLampModeEntity()).isSameAs(savedMode))
                .extracting(LampEntity::getRed, LampEntity::getGreen, LampEntity::getBlue, LampEntity::getFadeMs)
                .containsExactly(
                        tuple(100, 150, 200, 500L),
                        tuple(10, 20, 30, 1200L)
                );
    }




    @Test
    @DisplayName("Загрузка списка режимов")
    void ifLoadLampModes_thenReturnMappedList() {
        LampEntity l1 = new LampEntity();
        l1.setRed(10); l1.setGreen(20); l1.setBlue(30); l1.setFadeMs(500L);
        LampEntity l2 = new LampEntity();
        l2.setRed(40); l2.setGreen(50); l2.setBlue(60); l2.setFadeMs(1000L);

        LampModeEntity mode = new LampModeEntity();
        mode.setId(1L);
        mode.setLampEntityList(List.of(l1, l2));

        Mockito.when(lampModeRepository.findAllForWithLamps()).thenReturn(List.of(mode));

        List<LampModeResponse> result = lampService.loadLampModes();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().id()).isEqualTo(1L);
        assertThat(result.getFirst().lamp1().red()).isEqualTo(10);
        assertThat(result.getFirst().lamp2().red()).isEqualTo(40);
    }

    @Test
    @DisplayName("Удаление режима по id")
    void ifRemoveMode_thenCallRepository() {
        lampService.removeMode(5L);

        Mockito.verify(lampModeRepository).deleteById(5L);
    }




}