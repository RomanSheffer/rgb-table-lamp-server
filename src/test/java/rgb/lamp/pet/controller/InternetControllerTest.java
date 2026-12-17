package rgb.lamp.pet.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import rgb.lamp.pet.dto.LampDto;
import rgb.lamp.pet.dto.LampStatusDto;
import rgb.lamp.pet.service.LampWebClient;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(InternetController.class)
class InternetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private LampWebClient lampWebClient;

    @Test
    @DisplayName("GET /api/lamp должен возвращать страницу index")
    void getLampPage_shouldReturnModelAndView() throws Exception {
        mockMvc.perform(get("/api/lamp")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));
    }

    @Test
    @DisplayName("POST /api/lamp/{lampId} должен отправлять цвет и возвращать 200")
    void internetDataForLamp_shouldReturnOk_whenDataIsValid() throws Exception {
        int lampId = 1;
        LampDto validDto = LampDto.builder()
                .red(255)
                .green(0)
                .blue(0)
                .fadeMs(800L)
                .build();

        mockMvc.perform(post("/api/lamp/{lampId}", lampId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validDto))
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string("успешно"));

        Mockito.verify(lampWebClient).sendColor(lampId, validDto);
    }

    @Test
    @DisplayName("GET /api/lamp/status должен возвращать JSON с состоянием обеих ламп")
    void checkingStatus_shouldReturnLampStatusDto() throws Exception {
        LampDto lamp1 = LampDto.builder()
                .red(255)
                .green(0)
                .blue(0)
                .fadeMs(800L)
                .build();
        LampDto lamp2 = LampDto.builder()
                .red(0)
                .green(120)
                .blue(255)
                .fadeMs(500L)
                .build();
        LampStatusDto mockResponseDto = new LampStatusDto(lamp1, lamp2, true, true);

        Mockito.when(lampWebClient.getStatus()).thenReturn(mockResponseDto);

        mockMvc.perform(get("/api/lamp/status")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.lamp1.r").value(255))
                .andExpect(jsonPath("$.lamp1.g").value(0))
                .andExpect(jsonPath("$.lamp1.b").value(0))
                .andExpect(jsonPath("$.lamp1.fadeMs").value(800))
                .andExpect(jsonPath("$.lamp2.r").value(0))
                .andExpect(jsonPath("$.lamp2.g").value(120))
                .andExpect(jsonPath("$.lamp2.b").value(255))
                .andExpect(jsonPath("$.lamp2.fadeMs").value(500))
                .andExpect(jsonPath("$.isActive").value(true))
                .andExpect(jsonPath("$.isWorking").value(true));
    }

    @Test
    @DisplayName("POST /api/lamp/{lampId} должен возвращать 400 Bad Request, если передан невалидный цвет")
    void internetDataForLamp_shouldReturnBadRequest_whenColorIsInvalid() throws Exception {
        int lampId = 1;
        LampDto invalidDto = LampDto.builder()
                .red(999)
                .green(0)
                .blue(0)
                .fadeMs(800L)
                .build();

        mockMvc.perform(post("/api/lamp/{lampId}", lampId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto))
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isBadRequest());

        Mockito.verifyNoInteractions(lampWebClient);
    }
}
