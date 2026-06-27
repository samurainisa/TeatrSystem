package ru.teatr.theatre;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PlayRepository extends JpaRepository<PlayEntity, Long> {
    @Query(
        """
        select p from PlayEntity p
        where (:q is null or :q = '' or
            lower(p.title) like lower(concat('%', :q, '%')) or
            lower(coalesce(p.genre, '')) like lower(concat('%', :q, '%')) or
            lower(coalesce(p.description, '')) like lower(concat('%', :q, '%')) or
            lower(coalesce(p.ageRating, '')) like lower(concat('%', :q, '%'))
        )
        """
    )
    Page<PlayEntity> search(@Param("q") String q, Pageable pageable);
}

