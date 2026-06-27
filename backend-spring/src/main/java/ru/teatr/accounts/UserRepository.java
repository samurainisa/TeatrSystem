package ru.teatr.accounts;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByUsername(String username);

    boolean existsByRole(UserRole role);

    @Query(
        """
        select u from UserEntity u
        where (:q is null or :q = '' or
            lower(u.username) like lower(concat('%', :q, '%')) or
            lower(coalesce(u.email, '')) like lower(concat('%', :q, '%')) or
            lower(coalesce(u.firstName, '')) like lower(concat('%', :q, '%')) or
            lower(coalesce(u.lastName, '')) like lower(concat('%', :q, '%')) or
            lower(coalesce(u.phone, '')) like lower(concat('%', :q, '%')) or
            (:role is not null and u.role = :role)
        )
        """
    )
    Page<UserEntity> search(@Param("q") String q, @Param("role") UserRole role, Pageable pageable);
}
