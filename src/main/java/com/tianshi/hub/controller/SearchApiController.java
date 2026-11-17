package com.tianshi.hub.controller;

import com.tianshi.hub.entity.Dossier;
import com.tianshi.hub.entity.Post;
import com.tianshi.hub.entity.Prompt;
import com.tianshi.hub.entity.Project;
import com.tianshi.hub.entity.Resource;
import com.tianshi.hub.entity.SystemStep;
import com.tianshi.hub.entity.Work;
import com.tianshi.hub.service.SearchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
public class SearchApiController {

    private static final int MAX_QUERY_LENGTH = 50;

    private final SearchService searchService;

    public SearchApiController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/api/search")
    public SearchApiResponse search(@RequestParam(required = false) String q) {
        String query = q == null ? "" : q.trim();
        if (query.isEmpty()) {
            return new SearchApiResponse(List.of(), 0);
        }
        if (query.length() > MAX_QUERY_LENGTH) {
            query = query.substring(0, MAX_QUERY_LENGTH);
        }

        SearchService.SearchResults results = searchService.search(query);
        List<SearchResultDto> items = new ArrayList<>();
        results.works().forEach(work -> items.add(toWorkResult(work)));
        results.dossiers().forEach(dossier -> items.add(toDossierResult(dossier)));
        results.projects().forEach(project -> items.add(toProjectResult(project)));
        results.prompts().forEach(prompt -> items.add(toPromptResult(prompt)));
        results.systems().forEach(step -> items.add(toSystemResult(step)));
        results.posts().forEach(post -> items.add(toPostResult(post)));
        results.resources().forEach(resource -> items.add(toResourceResult(resource)));
        return new SearchApiResponse(List.copyOf(items), items.size());
    }

    private SearchResultDto toWorkResult(Work work) {
        return new SearchResultDto("work", work.getName(), work.getSlug(), work.getMeta(), null, 2, work.getPanel());
    }

    private SearchResultDto toDossierResult(Dossier dossier) {
        return new SearchResultDto("dossier", dossier.getName(), dossier.getSlug(), dossier.getCategory(),
                null, 3, dossier.getPanel());
    }

    private SearchResultDto toPromptResult(Prompt prompt) {
        String text = prompt.getText() == null ? "" : prompt.getText().replaceAll("\\s+", " ").trim();
        String summary = text.length() > 46 ? text.substring(0, 46) + "…" : text;
        return new SearchResultDto("prompt", prompt.getName(), prompt.getSlug(), summary, null, null, null);
    }

    private SearchResultDto toProjectResult(Project project) {
        return new SearchResultDto("project", project.getTitle(), project.getSlug(), project.getSummary(),
                "/projects/" + project.getSlug(), 3, null);
    }

    private SearchResultDto toSystemResult(SystemStep step) {
        String summary = step.getSystemName() + " · " + (step.getCopyText() == null ? "" : step.getCopyText());
        if (summary.length() > 60) summary = summary.substring(0, 60) + "…";
        return new SearchResultDto("system", step.getTitle(), step.getSystemSlug(), summary, null, 6, null);
    }

    private SearchResultDto toPostResult(Post post) {
        return new SearchResultDto("post", post.getTitle(), post.getSlug(), post.getSummary(),
                "/notes/" + post.getSlug(), 7, null);
    }

    private SearchResultDto toResourceResult(Resource resource) {
        return new SearchResultDto("resource", resource.getTitle(), resource.getSlug(), resource.getSummary(),
                "/resources/" + resource.getSlug(), null, null);
    }

    public record SearchResultDto(String type, String title, String slug, String summary, String url,
                                  Integer chapter, String panel) {
    }

    public record SearchApiResponse(List<SearchResultDto> results, long total) {
    }
}
