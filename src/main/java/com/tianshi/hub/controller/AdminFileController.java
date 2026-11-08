package com.tianshi.hub.controller;

import com.tianshi.hub.exception.FileStorageException;
import com.tianshi.hub.service.FileStorageService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminFileController {

    private final FileStorageService fileStorageService;

    public AdminFileController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/files")
    public String files(Model model) {
        model.addAttribute("pageTitle", "文件管理");
        model.addAttribute("files", fileStorageService.listImageFiles());
        return "admin/files/list";
    }

    @PostMapping(value = "/upload", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "kind", defaultValue = "image") String kind) {
        try {
            String url = switch (kind == null ? "image" : kind.toLowerCase()) {
                case "video" -> fileStorageService.storeVideo(file);
                case "audio" -> fileStorageService.storeAudio(file);
                default -> fileStorageService.store(file);
            };
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("ok", true);
            body.put("url", url);
            return ResponseEntity.ok(body);
        } catch (FileStorageException exception) {
            return error(HttpStatus.BAD_REQUEST, "INVALID_FILE", exception.getMessage());
        }
    }

    /** 成功 {ok,url}，失败 {ok:false,error:{code,message}}，与 CSRF/413 保持同一包络。 */
    private ResponseEntity<Map<String, Object>> error(HttpStatus status, String code, String message) {
        Map<String, Object> error = new LinkedHashMap<>();
        error.put("code", code);
        error.put("message", message);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ok", false);
        body.put("error", error);
        return ResponseEntity.status(status).body(body);
    }

    @PostMapping("/files/{name}/delete")
    public String delete(@PathVariable String name) {
        fileStorageService.delete(name);
        return "redirect:/admin/files";
    }
}
