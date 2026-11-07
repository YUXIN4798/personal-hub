package com.tianshi.hub.service;
import com.tianshi.hub.entity.Film;
import com.tianshi.hub.entity.World;
import java.util.List;
public interface VisualContentService {
    List<World> findPublishedWorlds();
    List<Film> findPublishedFilms();
}