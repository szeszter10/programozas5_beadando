package hu.mik.prog5.webapp.service;

import hu.mik.prog5.webapp.dto.TimeSlotDTO;
import hu.mik.prog5.webapp.entity.Availability;
import hu.mik.prog5.webapp.entity.Booking;
import hu.mik.prog5.webapp.entity.BookingStatus;
import hu.mik.prog5.webapp.entity.Sitter;
import hu.mik.prog5.webapp.repository.AvailabilityRepository;
import hu.mik.prog5.webapp.repository.BookingRepository;
import hu.mik.prog5.webapp.repository.SitterRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AvailabilityService {

    private final AvailabilityRepository availabilityRepository;
    private final BookingRepository bookingRepository;
    private final SitterRepository sitterRepository;

    //Megadja adott sitter adott napi időpontjait és jelöli, hogy foglalható-e.

    @Transactional(readOnly = true)
    public List<TimeSlotDTO> getSlotsForDate(Long sitterId, LocalDate date) {
        Sitter sitter = sitterRepository.findById(sitterId)
                .orElseThrow(() -> new EntityNotFoundException("Sitter ezzel az ID-val nem található: " + sitterId));

        // szabad időpontok az adott napra
        List<Availability> rules = availabilityRepository.findBySitter(sitter).stream()
                .filter(a -> a.getDayOfWeek() == date.getDayOfWeek())
                .toList();

        if (rules.isEmpty()) {
            return List.of();
        }

        // Foglalások lekérése az adott napra
        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();

        List<Booking> bookings = bookingRepository.findBySitterAndStartTimeBetween(sitter, dayStart, dayEnd);

        // Foglalt kezdőidőpontok
        Set<LocalDateTime> bookedStartTimes = new HashSet<>();
        for (Booking b : bookings) {
            if (b.getStatus() == BookingStatus.CANCELLED) continue;

            int slots = b.getDurationSlots() != null ? b.getDurationSlots() : 1;
            LocalDateTime t = b.getStartTime();

            for (int i = 0; i < slots; i++) {
                bookedStartTimes.add(t.plusMinutes(30L * i));
            }
        }

        //időpont generálás félóránként elérhetőség alapján
        Set<LocalDateTime> allSlotStarts = new TreeSet<>();

        for (Availability a : rules) {
            LocalTime from = roundUpToHalfHour(a.getFromTime());
            LocalTime to = roundDownToHalfHour(a.getToTime());

            if (from == null || to == null) continue;
            if (!from.isBefore(to)) continue;

            LocalDateTime start = date.atTime(from);
            LocalDateTime end = date.atTime(to);

            while (start.isBefore(end)) {
                allSlotStarts.add(start);
                start = start.plusMinutes(30);
            }
        }

        // szabad időpontok
        List<TimeSlotDTO> result = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (LocalDateTime slotStart : allSlotStarts) {
            boolean available =
                    !bookedStartTimes.contains(slotStart)
                            && slotStart.isAfter(now);

            result.add(new TimeSlotDTO(slotStart, available));
        }

        return result;
    }

    // foglalható idpontok listája
    @Transactional(readOnly = true)
    public List<LocalDateTime> getFreeSlotStarts(Long sitterId, LocalDate date) {
        return getSlotsForDate(sitterId, date).stream()
                .filter(TimeSlotDTO::isAvailable)
                .map(TimeSlotDTO::getStartTime)
                .toList();
    }

    // félórára kerekítés

    private LocalTime roundUpToHalfHour(LocalTime t) {
        if (t == null) return null;
        int m = t.getMinute();
        if (m == 0 || m == 30) return t.withSecond(0).withNano(0);
        if (m < 30) return t.withMinute(30).withSecond(0).withNano(0);
        // m > 30 -> következő óra :00
        return t.plusHours(1).withMinute(0).withSecond(0).withNano(0);
    }

    private LocalTime roundDownToHalfHour(LocalTime t) {
        if (t == null) return null;
        int m = t.getMinute();
        if (m == 0 || m == 30) return t.withSecond(0).withNano(0);
        if (m < 30) return t.withMinute(0).withSecond(0).withNano(0);
        // m > 30 -> :30
        return t.withMinute(30).withSecond(0).withNano(0);
    }
}