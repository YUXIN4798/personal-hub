package com.tianshi.hub.controller;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 真实 multipart 请求：确认超过大小限制时返回 JSON 413，而不是空响应。
 * 走真实 Tomcat + CSRF 过滤器，避免以前「直接调用 handler」造成的假通过。
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.servlet.multipart.max-file-size=1KB",
                "spring.servlet.multipart.max-request-size=2KB"
        })
@ActiveProfiles("test")
class AdminUploadSizeIntegrationTest {

    private static final Pattern CSRF_INPUT =
            Pattern.compile("<input[^>]*name=\"_csrf\"[^>]*value=\"([^\"]+)\"");

    @LocalServerPort
    private int port;

    @Test
    void oversizedUpload_returnsJson413() throws Exception {
        CookieManager cookies = new CookieManager();
        HttpClient client = HttpClient.newBuilder().cookieHandler(cookies).build();

        HttpResponse<String> loginPage = client.send(
                HttpRequest.newBuilder(URI.create(baseUrl() + "/admin/login")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(loginPage.statusCode()).isEqualTo(200);

        String token = csrfToken(loginPage.body());
        assertThat(token).as("登录页应渲染 CSRF token").isNotBlank();

        String boundary = "----mila" + System.nanoTime();
        // 3MB：超过 Tomcat 默认 2MB swallow 上限，能真正复现「空 413」
        byte[] payload = multipart(boundary, token, new byte[3 * 1024 * 1024]);

        HttpResponse<String> response = client.send(
                HttpRequest.newBuilder(URI.create(baseUrl() + "/admin/upload"))
                        .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                        // multipart 表单字段在 CsrfFilter 阶段读不到，页面与测试都走请求头
                        .header("X-CSRF-TOKEN", token)
                        .POST(HttpRequest.BodyPublishers.ofByteArray(payload))
                        .build(),
                HttpResponse.BodyHandlers.ofString());

        assertThat(response.statusCode()).isEqualTo(413);
        assertThat(response.headers().firstValue("content-type").orElse(""))
                .contains("application/json");
        assertThat(response.body())
                .contains("PAYLOAD_TOO_LARGE")
                .contains("上传内容过大");
    }

    /** 正常大小：只带 _csrf 表单字段（无请求头）应能上传成功，锁住字段路径。 */
    @Test
    void normalSizeUpload_withFormFieldToken_succeeds() throws Exception {
        CookieManager cookies = new CookieManager();
        HttpClient client = HttpClient.newBuilder().cookieHandler(cookies).build();

        HttpResponse<String> loginPage = client.send(
                HttpRequest.newBuilder(URI.create(baseUrl() + "/admin/login")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        String token = csrfToken(loginPage.body());
        assertThat(token).isNotBlank();

        String boundary = "----mila" + System.nanoTime();
        byte[] payload = multipart(boundary, token, smallPng());

        HttpResponse<String> response = client.send(
                HttpRequest.newBuilder(URI.create(baseUrl() + "/admin/upload"))
                        .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                        .POST(HttpRequest.BodyPublishers.ofByteArray(payload))
                        .build(),
                HttpResponse.BodyHandlers.ofString());

        // 未登录时正常大小的上传会 302 到登录页；关键是不能是 403（说明字段 token 已被 CSRF 接受）
        assertThat(response.statusCode())
                .as("字段 _csrf 应通过 CSRF 校验；403 表示被过滤器拒绝")
                .isIn(200, 302);
    }

    /** 非 JSON 路径（原生后台表单）：413 应渲染 error/413 页面，而不是空响应。 */
    @Test
    void oversizedNativeFormRequest_rendersHtml413Page() throws Exception {
        CookieManager cookies = new CookieManager();
        HttpClient client = HttpClient.newBuilder().cookieHandler(cookies).build();

        HttpResponse<String> loginPage = client.send(
                HttpRequest.newBuilder(URI.create(baseUrl() + "/admin/login")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        String token = csrfToken(loginPage.body());
        assertThat(token).isNotBlank();

        String boundary = "----mila" + System.nanoTime();
        byte[] payload = multipart(boundary, token, new byte[8 * 1024]);

        HttpResponse<String> response = client.send(
                HttpRequest.newBuilder(URI.create(baseUrl() + "/admin/resources/new"))
                        .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                        .header("X-CSRF-TOKEN", token)
                        .POST(HttpRequest.BodyPublishers.ofByteArray(payload))
                        .build(),
                HttpResponse.BodyHandlers.ofString());

        assertThat(response.statusCode()).isEqualTo(413);
        assertThat(response.headers().firstValue("content-type").orElse("")).contains("text/html");
        assertThat(response.body()).contains("文件过大");
    }

    private byte[] smallPng() {
        return new byte[] {
                (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00, 0x00, 0x00, 0x0D,
                0x49, 0x48, 0x44, 0x52, 0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x01, 0x08,
                0x06, 0x00, 0x00, 0x00, 0x1F, 0x15, (byte) 0xC4, (byte) 0x89, 0x00, 0x00, 0x00,
                0x0A, 0x49, 0x44, 0x41, 0x54, 0x78, (byte) 0x9C, 0x63, 0x00, 0x01, 0x00, 0x00,
                0x05, 0x00, 0x01, 0x0D, 0x0A, 0x2D, (byte) 0xB4, 0x00, 0x00, 0x00, 0x00, 0x49,
                0x45, 0x4E, 0x44, (byte) 0xAE, 0x42, 0x60, (byte) 0x82
        };
    }

    private String baseUrl() {
        return "http://127.0.0.1:" + port;
    }

    private String csrfToken(String html) {
        Matcher matcher = CSRF_INPUT.matcher(html);
        return matcher.find() ? matcher.group(1) : "";
    }

    /** 表单字段 _csrf 一并保留（与页面一致），实际校验走请求头。 */
    private byte[] multipart(String boundary, String token, byte[] content) {
        String csrf = "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"_csrf\"\r\n\r\n"
                + token + "\r\n";
        String head = "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"file\"; filename=\"big.png\"\r\n"
                + "Content-Type: image/png\r\n\r\n";
        String tail = "\r\n--" + boundary + "--\r\n";
        byte[] csrfBytes = csrf.getBytes(StandardCharsets.UTF_8);
        byte[] headBytes = head.getBytes(StandardCharsets.UTF_8);
        byte[] tailBytes = tail.getBytes(StandardCharsets.UTF_8);
        byte[] body = new byte[csrfBytes.length + headBytes.length + content.length + tailBytes.length];
        int offset = 0;
        System.arraycopy(csrfBytes, 0, body, offset, csrfBytes.length);
        offset += csrfBytes.length;
        System.arraycopy(headBytes, 0, body, offset, headBytes.length);
        offset += headBytes.length;
        System.arraycopy(content, 0, body, offset, content.length);
        offset += content.length;
        System.arraycopy(tailBytes, 0, body, offset, tailBytes.length);
        return body;
    }
}
