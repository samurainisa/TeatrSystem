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
import ru.teatr.theatre.dto.HallDto;
import ru.teatr.theatre.dto.HallUpsertRequest;

@RestController
@RequestMapping("/api/halls")
public class HallController {
    private final HallService halls;

    public HallController(HallService halls) {
        this.halls = halls;
    }

    @GetMapping("/")
    public DrfPage<HallDto> list(
        @RequestParam(value = "search", required = false) String search,
        @RequestParam(value = "ordering", required = false) String ordering,
        @RequestParam(value = "page", defaultValue = "1") int page
    ) {
        var result = halls.list(search, ordering, page).map(HallDto::from);
        return Paging.toDrf(result, page, Paging.params(search, ordering));
    }

    @GetMapping("/{id}/")
    public HallDto retrieve(@PathVariable("id") long id) {
        return HallDto.from(halls.getOrThrow(id));
    }

    @PostMapping("/")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public ResponseEntity<HallDto> create(@Valid @RequestBody HallUpsertRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(HallDto.from(halls.create(req)));
    }

    @PatchMapping("/{id}/")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public HallDto update(@PathVariable("id") long id, @Valid @RequestBody HallUpsertRequest req) {
        return HallDto.from(halls.update(id, req));
    }

    @DeleteMapping("/{id}/")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable("id") long id) {
        halls.delete(id);
        return ResponseEntity.noContent().build();
    }
}

