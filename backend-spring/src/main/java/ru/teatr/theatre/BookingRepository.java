package ru.teatr.theatre;

import java.util.Optional;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<BookingEntity, Long> {
    @EntityGraph(attributePaths = {"user", "session", "session.play", "session.hall"})
    @Query(
        """
        select b from BookingEntity b
        join b.user u
        join b.session s
        join s.play p
        join s.hall h
        where (:q is null or :q = '' or
            lower(u.username) like lower(concat('%', :q, '%')) or
            lower(p.title) like lower(concat('%', :q, '%')) or
            lower(h.name) like lower(concat('%', :q, '%')) or
            (:status is not null and b.status = :status)
        )
        """
    )
    Page<BookingEntity> searchAll(@Param("q") String q, @Param("status") BookingStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"user", "session", "session.play", "session.hall"})
    @Query(
        """
        select b from BookingEntity b
        join b.user u
        join b.session s
        join s.play p
        join s.hall h
        where u.id = :userId
          and (:q is null or :q = '' or
            lower(u.username) like lower(concat('%', :q, '%')) or
            lower(p.title) like lower(concat('%', :q, '%')) or
            lower(h.name) like lower(concat('%', :q, '%')) or
            (:status is not null and b.status = :status)
        )
        """
    )
    Page<BookingEntity> searchByUserId(
        @Param("userId") long userId,
        @Param("q") String q,
        @Param("status") BookingStatus status,
        Pageable pageable
    );

    @Query(
        """
        select coalesce(sum(b.quantity), 0) from BookingEntity b
        where b.session.id = :sessionId
          and b.status <> :excluded
        """
    )
    int sumQuantityBySessionIdExcludingStatus(@Param("sessionId") long sessionId, @Param("excluded") BookingStatus excluded);

    @EntityGraph(attributePaths = {"user", "session", "session.play", "session.hall"})
    @Query("select b from BookingEntity b where b.id = :id")
    Optional<BookingEntity> findDetailedById(@Param("id") long id);

    interface StatusCountRow {
        BookingStatus getStatus();

        long getTotal();
    }

    @Query("select b.status as status, count(b) as total from BookingEntity b group by b.status")
    List<StatusCountRow> countByStatus();

    @Query(
        value =
            "select avg(extract(epoch from (confirmed_at - created_at))) " +
            "from bookings where status = 'confirmed' and confirmed_at is not null",
        nativeQuery = true
    )
    Double avgConfirmationWaitSeconds();
}
