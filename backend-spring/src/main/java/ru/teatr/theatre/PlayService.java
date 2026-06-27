package ru.teatr.theatre;

import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import ru.teatr.api.ApiException;
import ru.teatr.api.Ordering;
import ru.teatr.theatre.dto.PlayUpsertRequest;

@Service
public class PlayService {
    private static final int PAGE_SIZE = 20;
    private static final Map<String, String> PLAY_ORDERING = Map.of(
        "title", "title",
        "genre", "genre",
        "duration_minutes", "durationMinutes",
        "created_at", "createdAt"
    );

    private final PlayRepository plays;

    public PlayService(PlayRepository plays) {
        this.plays = plays;
    }

    public Page<PlayEntity> list(String search, String ordering, int page) {
        int safePage = Math.max(page, 1);
        Sort sort = Ordering.parse(ordering, PLAY_ORDERING);
        Pageable pageable = PageRequest.of(safePage - 1, PAGE_SIZE, sort);
        return plays.search(search, pageable);
    }

    public PlayEntity getOrThrow(long id) {
        return plays.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Спектакль не найден."));
    }

    public PlayEntity create(PlayUpsertRequest req) {
        PlayEntity p = new PlayEntity();
        apply(p, req);
        return plays.save(p);
    }

    public PlayEntity update(long id, PlayUpsertRequest req) {
        PlayEntity p = getOrThrow(id);
        apply(p, req);
        return plays.save(p);
    }

    public void delete(long id) {
        PlayEntity p = getOrThrow(id);
        plays.delete(p);
    }

    private static void apply(PlayEntity p, PlayUpsertRequest req) {
        p.setTitle(req.getTitle());
        p.setGenre(req.getGenre());
        p.setAgeRating(req.getAgeRating());
        p.setDurationMinutes(req.getDurationMinutes());
        p.setDescription(req.getDescription());
    }
}

