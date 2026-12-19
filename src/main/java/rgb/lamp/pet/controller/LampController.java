package rgb.lamp.pet.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rgb.lamp.pet.dto.LampModeResponse;
import rgb.lamp.pet.dto.LampStatusDto;
import rgb.lamp.pet.service.LampService;

import java.util.List;

@Slf4j
@Tag(name = "эндпоинты для работы с  режимами лампы")
@RestController
@RequestMapping("/api/modes")
@RequiredArgsConstructor
public class LampController {

    private final LampService lampService;

    @Operation(summary = "сохранить режим лампы", description = "сохраняет выстроенный режим")
    @PostMapping()
    public ResponseEntity<String> saveMode(@Valid @RequestBody LampStatusDto request) {

        log.info("LampController сохранение режима - saveMode ");

        lampService.saveLampMode(request);
        return ResponseEntity.ok("сохранено");
    }

    @Operation(summary = "загрузка всех режимов", description = "подгружает во фронт все сохраненные режимы")
    @GetMapping()
    public ResponseEntity<List<LampModeResponse>> loadAllModes() {

        log.info("LampController загрузка всех режимов - loadAllModes ");

        return ResponseEntity.ok(lampService.loadLampModes());
    }

    @Operation(summary = "удалить режим лампы", description = "удаляет выбранный режим по id")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> removeMode(@PathVariable Long id) {

        log.info("LampController удаление режима по id {} - removeMode", id);

        lampService.removeMode(id);
        return ResponseEntity.ok("режим удален");
    }


}
