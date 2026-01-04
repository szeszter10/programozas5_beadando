package hu.mik.prog5.webapp.repository;

import hu.mik.prog5.webapp.entity.Booking;
import hu.mik.prog5.webapp.entity.Sitter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByOwner_User_UsernameOrderByStartTimeDesc(String username);

    List<Booking> findBySitterAndStartTimeBetween(Sitter sitter, LocalDateTime from, LocalDateTime to);

    List<Booking> findBySitter_User_UsernameOrderByStartTimeDesc(String username);

    //  Idősáv ütközés ellenőrzés
    // language=PostgreSQL
    @Query(value = """
        select exists (
          select 1
          from booking b
          where b.sitter_id = :sitterId
            and b.status in ('REQUESTED', 'CONFIRMED')
            and b.start_time < :newEnd
            and (b.start_time + (b.duration_slots * interval '30 minutes')) > :newStart
        )
    """, nativeQuery = true)
    boolean existsOverlapping(@Param("sitterId") Long sitterId,
                              @Param("newStart") LocalDateTime newStart,
                              @Param("newEnd") LocalDateTime newEnd);

   }
