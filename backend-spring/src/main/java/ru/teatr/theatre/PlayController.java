package ru.teatr.theatre;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ru.teatr.api.DrfPage;
import ru.teatr.api.Paging;
import ru.teatr.theatre.dto.PlayDto;
import ru.teatr.theatre.dto.PlayUpsertRequest;

@RestController
@RequestMapping("/api/plays")
public class PlayController {
    private final PlayService plays;

    public PlayController(PlayService plays) {
        this.plays = plays;
    }

    @GetMapping("/")
    public DrfPage<PlayDto> list(
        @RequestParam(value = "search", required = false) String search,
        @RequestParam(value = "ordering", required = false) String ordering,
        @RequestParam(value = "page", defaultValue = "1") int page
    ) {
        var result = plays.list(search, ordering, page).map(PlayDto::from);
        return Paging.toDrf(result, page, Paging.params(search, ordering));
    }

    @GetMapping("/{id}/")
    public PlayDto retrieve(@PathVariable("id") long id) {
        return PlayDto.from(plays.getOrThrow(id));
    }

    @PostMapping("/")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public ResponseEntity<PlayDto> create(@Valid @RequestBody PlayUpsertRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(PlayDto.from(plays.create(req)));
    }

    @PatchMapping("/{id}/")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public PlayDto update(@PathVariable("id") long id, @Valid @RequestBody PlayUpsertRequest req) {
        return PlayDto.from(plays.update(id, req));
    }

    @DeleteMapping("/{id}/")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable("id") long id) {
        plays.delete(id);
        return ResponseEntity.noContent().build();
    }
}

