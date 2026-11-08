package com.tianshi.hub.controller;

import com.tianshi.hub.entity.MusicTrack;
import com.tianshi.hub.service.MusicAdminService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class MusicApiControllerTest {

    @Mock
    private MusicAdminService service;

    @Test
    void list_returnsPublishedTracksWithCache() throws Exception {
        MusicTrack track = new MusicTrack();
        track.setSlug("white");
        track.setTitle("White");
        track.setArtist("Kevin MacLeod");
        track.setSrc("/media/music/white.mp3");
        when(service.findPublishedTracks()).thenReturn(List.of(track));

        mockMvc().perform(get("/api/music"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control",
                        org.hamcrest.Matchers.containsString("max-age=60")))
                .andExpect(jsonPath("$.ok").value(true))
                .andExpect(jsonPath("$.data[0].id").value("white"))
                .andExpect(jsonPath("$.data[0].title").value("White"))
                .andExpect(jsonPath("$.data[0].src").value("/media/music/white.mp3"));
    }

    private MockMvc mockMvc() {
        return MockMvcBuilders.standaloneSetup(new MusicApiController(service)).build();
    }
}
