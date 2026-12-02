package org.example.chargewisebackend.reservation;

import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findAllByOrderByStartAtAsc();

    @Query("select count(r) > 0 from Reservation r where r.charger.id = :chargerId and r.cancelled = false and r.startAt < :endAt and r.endAt > :startAt")
    boolean hasOverlap(@Param("chargerId") Long chargerId, @Param("startAt") Instant startAt, @Param("endAt") Instant endAt);
}
