package ru.teatr.accounts;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ru.teatr.accounts.dto.AdminUserDto;
import ru.teatr.accounts.dto.AdminUserUpdateRequest;
import ru.teatr.api.DrfPage;
import ru.teatr.api.Paging;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {
    private final UserService users;

    public AdminUserController(UserService users) {
        this.users = users;
    }

    @GetMapping("/")
    public DrfPage<AdminUserDto> list(
        @RequestParam(value = "search", required = false) String search,
        @RequestParam(value = "ordering", required = false) String ordering,
        @RequestParam(value = "page", defaultValue = "1") int page
    ) {
        var result = users.listUsers(search, ordering, page);
        var dtoPage = result.map(AdminUserDto::from);
        return Paging.toDrf(dtoPage, page, Paging.params(search, ordering));
    }

    @GetMapping("/{id}/")
    public AdminUserDto retrieve(@PathVariable("id") long id) {
        return AdminUserDto.from(users.findByIdOrThrow(id));
    }

    @PatchMapping("/{id}/")
    public AdminUserDto update(@PathVariable("id") long id, @Valid @RequestBody AdminUserUpdateRequest req) {
        return AdminUserDto.from(users.adminUpdateUser(id, req));
    }
}
