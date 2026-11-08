package com.tianshi.hub.controller;

import com.tianshi.hub.dto.SiteConfigForm;
import com.tianshi.hub.service.SiteConfigKeys;
import com.tianshi.hub.service.SiteConfigService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@ExtendWith(MockitoExtension.class)
class AdminSiteConfigControllerTest {

    @Mock
    private SiteConfigService siteConfigService;

    @Test
    void editForm_回显首屏文案与八个章节() throws Exception {
        when(siteConfigService.get(anyString(), anyString()))
                .thenAnswer(invocation -> invocation.getArgument(1));

        MvcResult result = mockMvc().perform(get("/admin/site-config"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/site-config/form"))
                .andExpect(model().attributeExists("siteConfigForm"))
                .andReturn();

        SiteConfigForm form = (SiteConfigForm) result.getModelAndView().getModel().get("siteConfigForm");
        assertThat(form.getNameFirst()).isEqualTo(SiteConfigKeys.DEFAULT_HERO_NAME_FIRST);
        assertThat(form.getFocus1()).isEqualTo(SiteConfigKeys.DEFAULT_HERO_FOCUS_1);
        assertThat(form.getSlogan()).isEqualTo(SiteConfigKeys.DEFAULT_HERO_SLOGAN);
        assertThat(form.getChapters()).hasSize(8);
        assertThat(form.getChapters().get(0).getCode()).isEqualTo("SURFACE");
        assertThat(form.getChapters().get(7).getName()).isEqualTo("创作手记");
    }

    @Test
    void update_保存首屏与章节后重定向() throws Exception {
        mockMvc().perform(post("/admin/site-config")
                        .param("nameFirst", "Cao")
                        .param("nameLast", "Mingxuan")
                        .param("nameZh", "曹铭轩")
                        .param("focus1", "第一行改")
                        .param("focus2", "第二行改")
                        .param("focus3", "第三行改")
                        .param("slogan", "新标语")
                        .param("internship", "2028 届 · 实习")
                        .param("chapters[0].code", "SURFACE")
                        .param("chapters[0].name", "起点改"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/site-config"))
                .andExpect(flash().attribute("successMessage", "首页设置已保存"));

        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> valueCaptor = ArgumentCaptor.forClass(String.class);
        verify(siteConfigService, times(8 + SiteConfigKeys.CHAPTERS.size()))
                .upsert(keyCaptor.capture(), valueCaptor.capture());

        assertThat(keyCaptor.getAllValues()).contains(
                SiteConfigKeys.HERO_NAME_FIRST,
                SiteConfigKeys.HERO_NAME_LAST,
                SiteConfigKeys.HERO_NAME_ZH,
                SiteConfigKeys.HERO_FOCUS_1,
                SiteConfigKeys.HERO_FOCUS_2,
                SiteConfigKeys.HERO_FOCUS_3,
                SiteConfigKeys.HERO_SLOGAN,
                SiteConfigKeys.HERO_INTERNSHIP,
                SiteConfigKeys.chapterNameKey("SURFACE")
        );
        assertThat(valueCaptor.getAllValues()).contains("第一行改", "新标语", "2028 届 · 实习", "起点改");
    }

    private MockMvc mockMvc() {
        return MockMvcBuilders.standaloneSetup(new AdminSiteConfigController(siteConfigService)).build();
    }
}
