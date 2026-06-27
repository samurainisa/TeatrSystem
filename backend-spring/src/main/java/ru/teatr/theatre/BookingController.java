package ru.teatr.theatre;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
import ru.teatr.security.AuthUserDetails;
import ru.teatr.theatre.dto.BookingCreateRequest;
import ru.teatr.theatre.dto.BookingDto;
import ru.teatr.theatre.dto.BookingUpdateRequest;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingService bookings;

    public BookingController(BookingService bookings) {
        this.bookings = bookings;
    }

    @GetMapping("/")
    public DrfPage<BookingDto> list(
        @AuthenticationPrincipal AuthUserDetails principal,
        @RequestParam(value = "search", required = false) String search,
        @RequestParam(value = "ordering", required = false) String ordering,
        @RequestParam(value = "page", defaultValue = "1") int page
    ) {
        var result = bookings.list(principal, search, ordering, page).map(bookings::toDto);
        return Paging.toDrf(result, page, Paging.params(search, ordering));
    }

    @GetMapping("/{id}/")
    public BookingDto retrieve(@AuthenticationPrincipal AuthUserDetails principal, @PathVariable("id") long id) {
        return bookings.retrieve(principal, id);
    }

    @PostMapping("/")
    public ResponseEntity<BookingDto> create(@AuthenticationPrincipal AuthUserDetails principal, @Valid @RequestBody BookingCreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookings.create(principal, req));
    }

    @PatchMapping("/{id}/")
    public BookingDto update(
        @AuthenticationPrincipal AuthUserDetails principal,
        @PathVariable("id") long id,
        @Valid @RequestBody BookingUpdateRequest req
    ) {
        return bookings.update(principal, id, req);
    }

    @DeleteMapping("/{id}/")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal AuthUserDetails principal, @PathVariable("id") long id) {
        bookings.delete(principal, id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/confirm/")
    public BookingDto confirm(@AuthenticationPrincipal AuthUserDetails principal, @PathVariable("id") long id) {
        return bookings.confirm(principal, id);
    }

    @PostMapping("/{id}/cancel/")
    public BookingDto cancel(@AuthenticationPrincipal AuthUserDetails principal, @PathVariable("id") long id) {
        return bookings.cancel(principal, id);
    }
}
