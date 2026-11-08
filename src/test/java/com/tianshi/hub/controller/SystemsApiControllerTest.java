package com.tianshi.hub.controller;

import com.tianshi.hub.entity.SystemStep;
import com.tianshi.hub.service.SystemStepAdminService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class SystemsApiControllerTest {

    @Mock
    private SystemStepAdminService service;

    @Test
    void list_groupsStepsBySystemAndSplitsLabels() throws Exception {
        when(service.findPublishedSteps()).thenReturn(List.of(
                step("creative-pipeline", "创作流程", "CREATIVE PIPELINE", "01 / A", "第一步", "镜头,光线"),
                step("creative-pipeline", "创作流程", "CREATIVE PIPELINE", "02 / B", "第二步", "节点"),
                step("application-engineering", "开发链路", "APPLICATION ENGINEERING", "01 / C", "拆模块", "Java,MySQL")
        ));

        mockMvc().perform(get("/api/systems"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].slug").value("creative-pipeline"))
                .andExpect(jsonPath("$.data[0].steps.length()").value(2))
                .andExpect(jsonPath("$.data[0].steps[0].labels.length()").value(2))
                .andExpect(jsonPath("$.data[0].steps[0].labels[1]").value("光线"))
                .andExpect(jsonPath("$.data[1].steps[0].title").value("拆模块"));
    }

    private SystemStep step(String slug, String name, String en, String stepEn, String title, String labels) {
        SystemStep step = new SystemStep();
        step.setSystemSlug(slug);
        step.setSystemName(name);
        step.setSystemEn(en);
        step.setStepEn(stepEn);
        step.setTitle(title);
        step.setCopyText("说明");
        step.setLabels(labels);
        step.setImage("surface.jpg");
        step.setPanel("images");
        step.setStatus("published");
        return step;
    }

    private MockMvc mockMvc() {
        return MockMvcBuilders.standaloneSetup(new SystemsApiController(service)).build();
    }
}
