package com.tianshi.hub.controller;

import com.tianshi.hub.config.AppProperties;
import com.tianshi.hub.service.HomeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final HomeService homeService;
    private final AppProperties appProperties;

    public HomeController(HomeService homeService, AppProperties appProperties) {
        this.homeService = homeService;
        this.appProperties = appProperties;
    }

    @GetMapping("/")
    public String index(Model model) {
        Path frontendIndex = Path.of(appProperties.getFrontendDir()).toAbsolutePath().normalize().resolve("index.html");
        if (Files.isRegularFile(frontendIndex)) {
            return "forward:/index.html";
        }
        model.addAttribute("homeContent", homeService.getHomeContent());
        model.addAttribute("pageTitle", "首页");
        return "index";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }
}
