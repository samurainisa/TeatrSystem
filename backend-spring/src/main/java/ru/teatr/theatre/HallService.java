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
import ru.teatr.theatre.dto.HallUpsertRequest;

@Service
public class HallService {
    private static final int PAGE_SIZE = 20;
    private static final Map<String, String> HALL_ORDERING = Map.of(
        "name", "name",
        "seats", "seats",
        "created_at", "createdAt"
    );

    private final HallRepository halls;

    public HallService(HallRepository halls) {
        this.halls = halls;
    }

    public Page<HallEntity> list(String search, String ordering, int page) {
        int safePage = Math.max(page, 1);
        Sort sort = Ordering.parse(ordering, HALL_ORDERING);
        Pageable pageable = PageRequest.of(safePage - 1, PAGE_SIZE, sort);
        return halls.search(search, pageable);
    }

    public HallEntity getOrThrow(long id) {
        return halls.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Зал не найден."));
    }

    public HallEntity create(HallUpsertRequest req) {
        HallEntity h = new HallEntity();
        apply(h, req);
        return halls.save(h);
    }

    public HallEntity update(long id, HallUpsertRequest req) {
        HallEntity h = getOrThrow(id);
        apply(h, req);
        return halls.save(h);
    }

    public void delete(long id) {
        HallEntity h = getOrThrow(id);
        halls.delete(h);
    }

    private static void apply(HallEntity h, HallUpsertRequest req) {
        h.setName(req.getName());
        h.setSeats(req.getSeats());
        h.setDescription(req.getDescription());
    }
}

