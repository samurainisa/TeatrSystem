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
import ru.teatr.theatre.dto.SessionDto;
import ru.teatr.theatre.dto.SessionUpsertRequest;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {
    private final SessionService sessions;

    public SessionController(SessionService sessions) {
        this.sessions = sessions;
    }

    @GetMapping("/")
    public DrfPage<SessionDto> list(
        @RequestParam(value = "search", required = false) String search,
        @RequestParam(value = "ordering", required = false) String ordering,
        @RequestParam(value = "page", defaultValue = "1") int page
    ) {
        var result = sessions.list(search, ordering, page).map(sessions::toDto);
        return Paging.toDrf(result, page, Paging.params(search, ordering));
    }

    @GetMapping("/{id}/")
    public SessionDto retrieve(@PathVariable("id") long id) {
        return sessions.toDto(sessions.getOrThrow(id));
    }

    @PostMapping("/")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public ResponseEntity<SessionDto> create(@Valid @RequestBody SessionUpsertRequest req) {
        var session = sessions.create(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(sessions.toDto(sessions.getOrThrow(session.getId())));
    }

    @PatchMapping("/{id}/")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public SessionDto update(@PathVariable("id") long id, @Valid @RequestBody SessionUpsertRequest req) {
        sessions.update(id, req);
        return sessions.toDto(sessions.getOrThrow(id));
    }

    @DeleteMapping("/{id}/")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable("id") long id) {
        sessions.delete(id);
        return ResponseEntity.noContent().build();
    }
}

