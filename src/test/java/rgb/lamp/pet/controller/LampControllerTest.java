package rgb.lamp.pet.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;
import rgb.lamp.pet.dto.LampDto;
import rgb.lamp.pet.dto.LampModeResponse;
import rgb.lamp.pet.dto.LampStatusDto;
import rgb.lamp.pet.service.LampService;

import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LampController.class)
class LampControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private LampService lampService;

    @Test
    @DisplayName(" post /api/modes тест сохранения режима- успешно ")
    void ifSave_thenReturnSuccessful() throws Exception{

        LampDto lamp1 = new LampDto(40,40,40,1000L);
        LampDto lamp2 = new LampDto(40,40,40,1000L);

        LampStatusDto lampStatusDto = new LampStatusDto(lamp1,lamp2,true,true);

        mockMvc.perform(post("/api/modes")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .content(objectMapper.writeValueAsString(lampStatusDto))
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("сохранено"));
        Mockito.verify(lampService).saveLampMode(lampStatusDto);
    }

    @Test
    @DisplayName("get /api/modes - получение списка LampModeResponse - успешно ")
    void ifGet_thenSuccessful() throws Exception{

        LampDto lamp1 = new LampDto(40,40,40,1000L);
        LampDto lamp2 = new LampDto(30,20,10,500L);
        LampModeResponse fakeLampModeResponse = new LampModeResponse(1L, lamp1,lamp2);
        List<LampModeResponse> fakeList = List.of(fakeLampModeResponse);

        Mockito.when(lampService.loadLampModes()).thenReturn(fakeList);
        mockMvc.perform(get("/api/modes")
                .with(user("admin").roles("ADMIN"))
        )
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(fakeList)));

        Mockito.verify(lampService).loadLampModes();

    }
    @Test
    @DisplayName("delete /api/modes/{id} - удаление режима - успешно ")
    void ifDelete_thenSuccessful() throws Exception{
        mockMvc.perform(delete("/api/modes/{id}", 3L)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
        )
                .andExpect(status().isOk());
    }

}