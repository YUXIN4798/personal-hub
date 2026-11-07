package com.tianshi.hub.service;
import com.tianshi.hub.entity.Film;
import com.tianshi.hub.entity.World;
import com.tianshi.hub.repository.FilmRepository;
import com.tianshi.hub.repository.WorldRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
public class VisualContentServiceImpl implements VisualContentService {
    private final WorldRepository worlds; private final FilmRepository films;
    public VisualContentServiceImpl(WorldRepository worlds,FilmRepository films){this.worlds=worlds;this.films=films;}
    @Transactional(readOnly=true) public List<World> findPublishedWorlds(){return worlds.findByStatusOrderBySortOrderAscIdAsc("published");}
    @Transactional(readOnly=true) public List<Film> findPublishedFilms(){return films.findByStatusOrderBySortOrderAscIdAsc("published");}
}