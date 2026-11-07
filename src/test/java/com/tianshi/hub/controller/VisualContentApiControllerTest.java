package com.tianshi.hub.controller;

import com.tianshi.hub.entity.Film;
import com.tianshi.hub.exception.ApiExceptionHandler;
import com.tianshi.hub.entity.World;
import com.tianshi.hub.service.VisualContentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class VisualContentApiControllerTest {

    @Mock
    private VisualContentService service;

    @Test
    void worlds_returnsFrontendContractAndPublicCache() throws Exception {
        World world = new World();
        world.setName("海面 · 夕照");
        world.setTitleEn("SURFACE");
        world.setDescription("暖金色的落日");
        world.setImage("surface.jpg");
        world.setTint("#d7b590");
        when(service.findPublishedWorlds()).thenReturn(List.of(world));

        mockMvc().perform(get("/api/worlds"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", containsString("public")))
                .andExpect(header().string("Cache-Control", containsString("max-age=60")))
                .andExpect(jsonPath("$.ok").value(true))
                .andExpect(jsonPath("$.data[0].title").value("SURFACE"))
                .andExpect(jsonPath("$.data[0].name").value("海面 · 夕照"))
                .andExpect(jsonPath("$.data[0].note").value("暖金色的落日"))
                .andExpect(jsonPath("$.data[0].image").value("surface.jpg"))
                .andExpect(jsonPath("$.data[0].tint").value("#d7b590"));

        verify(service).findPublishedWorlds();
    }

    @Test
    void films_returnsFrontendContractAndPublicCache() throws Exception {
        Film film = new Film();
        film.setName("海面循环");
        film.setTitleEn("SURFACE / A QUIET BEGINNING");
        film.setImage("surface.jpg");
        film.setSrc("surface.mp4");
        film.setTag("固定机位 · 循环影像");
        when(service.findPublishedFilms()).thenReturn(List.of(film));

        mockMvc().perform(get("/api/films"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", containsString("public")))
                .andExpect(header().string("Cache-Control", containsString("max-age=60")))
                .andExpect(jsonPath("$.ok").value(true))
                .andExpect(jsonPath("$.data[0].name").value("海面循环"))
                .andExpect(jsonPath("$.data[0].en").value("SURFACE / A QUIET BEGINNING"))
                .andExpect(jsonPath("$.data[0].image").value("surface.jpg"))
                .andExpect(jsonPath("$.data[0].src").value("surface.mp4"))
                .andExpect(jsonPath("$.data[0].tag").value("固定机位 · 循环影像"))
                .andExpect(jsonPath("$.data[0].panel").doesNotExist());

        verify(service).findPublishedFilms();
    }

    @Test
    void apiFailure_returnsJsonEnvelope() throws Exception {
        when(service.findPublishedWorlds()).thenThrow(new IllegalStateException("internal detail"));

        mockMvc().perform(get("/api/worlds"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.ok").value(false))
                .andExpect(jsonPath("$.error.code").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.error.message").value("服务暂时不可用，请稍后再试。"));
    }

    private MockMvc mockMvc() {
        return MockMvcBuilders.standaloneSetup(new VisualContentApiController(service))
                .setControllerAdvice(new ApiExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .build();
    }
}
