package com.tianshi.hub.service;

import com.tianshi.hub.repository.DossierRepository;
import com.tianshi.hub.repository.PostRepository;
import com.tianshi.hub.repository.PromptRepository;
import com.tianshi.hub.repository.ProjectRepository;
import com.tianshi.hub.repository.ResourceRepository;
import com.tianshi.hub.repository.SystemStepRepository;
import com.tianshi.hub.repository.WorkRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SearchServiceImpl implements SearchService {

    private static final int MAX_RESULTS_PER_GROUP = 20;

    private final ProjectRepository projectRepository;
    private final PostRepository postRepository;
    private final ResourceRepository resourceRepository;
    private final WorkRepository workRepository;
    private final PromptRepository promptRepository;
    private final DossierRepository dossierRepository;
    private final SystemStepRepository systemStepRepository;

    public SearchServiceImpl(
            ProjectRepository projectRepository,
            PostRepository postRepository,
            ResourceRepository resourceRepository,
            WorkRepository workRepository,
            PromptRepository promptRepository,
            DossierRepository dossierRepository,
            SystemStepRepository systemStepRepository
    ) {
        this.projectRepository = projectRepository;
        this.postRepository = postRepository;
        this.resourceRepository = resourceRepository;
        this.workRepository = workRepository;
        this.promptRepository = promptRepository;
        this.dossierRepository = dossierRepository;
        this.systemStepRepository = systemStepRepository;
    }

    @Override
    public SearchResults search(String query) {
        String escapedQuery = escapeLike(query);
        PageRequest limit = PageRequest.of(0, MAX_RESULTS_PER_GROUP);
        return new SearchResults(
                projectRepository.search(escapedQuery, limit),
                postRepository.search(escapedQuery, limit),
                resourceRepository.search(escapedQuery, limit),
                workRepository.search(escapedQuery, limit),
                promptRepository.search(escapedQuery, limit),
                dossierRepository.search(escapedQuery, limit),
                systemStepRepository.search(escapedQuery, limit)
        );
    }

    private String escapeLike(String query) {
        return query
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}