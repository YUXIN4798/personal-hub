package com.tianshi.hub.controller;

import jakarta.servlet.RequestDispatcher;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.ui.ConcurrentModel;

import static org.assertj.core.api.Assertions.assertThat;

/** context-path 下 ERROR_REQUEST_URI 仍带前缀，必须剥掉再判定，否则 /hub/api/** 会返回 HTML。 */
class SiteErrorControllerTest {

    @Test
    void apiErrorStaysJsonUnderContextPath() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/hub/api/nope");
        request.setContextPath("/hub");
        request.setAttribute(RequestDispatcher.ERROR_REQUEST_URI, "/hub/api/nope");
        request.setAttribute(RequestDispatcher.ERROR_STATUS_CODE, 404);
        MockHttpServletResponse response = new MockHttpServletResponse();

        Object result = new SiteErrorController().error(request, response, new ConcurrentModel());

        assertThat(result).isInstanceOf(ResponseEntity.class);
        assertThat(((ResponseEntity<?>) result).getStatusCode().value()).isEqualTo(404);
        assertThat(response.getStatus()).isEqualTo(404);
    }

    @Test
    void pageErrorStaysHtmlUnderContextPath() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/hub/works/foo");
        request.setContextPath("/hub");
        request.setAttribute(RequestDispatcher.ERROR_REQUEST_URI, "/hub/works/foo");
        request.setAttribute(RequestDispatcher.ERROR_STATUS_CODE, 404);
        MockHttpServletResponse response = new MockHttpServletResponse();

        Object result = new SiteErrorController().error(request, response, new ConcurrentModel());

        assertThat(result).isEqualTo("error/404");
    }
}
