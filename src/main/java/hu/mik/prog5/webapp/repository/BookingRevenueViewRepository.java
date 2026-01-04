package hu.mik.prog5.webapp.repository;

import hu.mik.prog5.webapp.entity.BookingRevenueView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface BookingRevenueViewRepository extends JpaRepository<BookingRevenueView, Long> {

    @Query("""
        select coalesce(sum(v.totalPrice), 0)
        from BookingRevenueView v
        where v.startTime between :from and :to
    """)
    Long sumRevenue(@Param("from") LocalDateTime from,
                    @Param("to") LocalDateTime to);
}
