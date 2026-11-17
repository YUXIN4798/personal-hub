package com.tianshi.hub.service;

import com.tianshi.hub.entity.Dossier;
import com.tianshi.hub.entity.Post;
import com.tianshi.hub.entity.Prompt;
import com.tianshi.hub.entity.Project;
import com.tianshi.hub.entity.Resource;
import com.tianshi.hub.entity.SystemStep;
import com.tianshi.hub.entity.Work;

import java.util.List;

public interface SearchService {

    SearchResults search(String query);

    record SearchResults(List<Project> projects, List<Post> posts, List<Resource> resources, List<Work> works,
                         List<Prompt> prompts, List<Dossier> dossiers, List<SystemStep> systems) {
    }
}