package ru.teatr.theatre;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HallRepository extends JpaRepository<HallEntity, Long> {
    @Query(
        """
        select h from HallEntity h
        where (:q is null or :q = '' or
            lower(h.name) like lower(concat('%', :q, '%')) or
            lower(coalesce(h.description, '')) like lower(concat('%', :q, '%'))
        )
        """
    )
    Page<HallEntity> search(@Param("q") String q, Pageable pageable);
}

