package com.tianshi.hub.controller;

import com.tianshi.hub.config.AppProperties;
import com.tianshi.hub.config.FrontendPaths;
import com.tianshi.hub.service.HomeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.nio.file.Path;
import java.util.Optional;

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
        Optional<Path> frontend = FrontendPaths.resolve(appProperties);
        if (frontend.isPresent()) {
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