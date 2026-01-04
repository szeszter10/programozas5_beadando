package hu.mik.prog5.webapp.service;

import hu.mik.prog5.webapp.repository.BookingRevenueViewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final BookingRevenueViewRepository revenueViewRepository;

    @Transactional(readOnly = true)
    public Long revenueCompleted(LocalDate from, LocalDate to) {
        if (from == null || to == null) {throw new IllegalArgumentException("from/to kötelező");}

        if (to.isBefore(from)) {throw new IllegalArgumentException("to nem lehet kisebb, mint from");}

        LocalDateTime start = from.atStartOfDay();
        LocalDateTime endInclusive = to.plusDays(1).atStartOfDay().minusNanos(1);

        return revenueViewRepository.sumRevenue(start, endInclusive);
    }
}
