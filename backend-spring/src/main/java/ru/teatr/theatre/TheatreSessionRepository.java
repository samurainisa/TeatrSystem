package ru.teatr.theatre;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TheatreSessionRepository extends JpaRepository<TheatreSessionEntity, Long> {
    @EntityGraph(attributePaths = {"play", "hall"})
    @Query(
        """
        select s from TheatreSessionEntity s
        join s.play p
        join s.hall h
        where (:q is null or :q = '' or
            lower(p.title) like lower(concat('%', :q, '%')) or
            lower(h.name) like lower(concat('%', :q, '%'))
        )
        """
    )
    Page<TheatreSessionEntity> search(@Param("q") String q, Pageable pageable);

    @EntityGraph(attributePaths = {"play", "hall"})
    @Query("select s from TheatreSessionEntity s where s.id = :id")
    Optional<TheatreSessionEntity> findDetailedById(@Param("id") long id);
}
