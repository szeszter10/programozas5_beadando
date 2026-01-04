package hu.mik.prog5.webapp.service;

import hu.mik.prog5.webapp.dto.BookingDTO;
import hu.mik.prog5.webapp.dto.CreateBookingDTO;
import hu.mik.prog5.webapp.entity.Booking;
import hu.mik.prog5.webapp.entity.BookingStatus;
import hu.mik.prog5.webapp.entity.Dog;
import hu.mik.prog5.webapp.entity.Owner;
import hu.mik.prog5.webapp.entity.Sitter;
import hu.mik.prog5.webapp.repository.BookingRepository;
import hu.mik.prog5.webapp.repository.DogRepository;
import hu.mik.prog5.webapp.repository.SitterRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BookingService {

    private final BookingRepository bookingRepository;
    private final DogRepository dogRepository;
    private final SitterRepository sitterRepository;
    private final ModelMapper modelMapper;

    @Transactional(readOnly = true)
    public List<BookingDTO> listMyBookings(String username) {
        return bookingRepository.findByOwner_User_UsernameOrderByStartTimeDesc(username)
                .stream()
                .map(this::toDto)
                .toList();
    }

    public BookingDTO createBooking(String username, CreateBookingDTO dto) {

        Sitter sitter = sitterRepository.findById(dto.getSitterId())
                .orElseThrow(() -> new EntityNotFoundException("Sitter nem található"));

        if (Boolean.FALSE.equals(sitter.getApproved())) {throw new IllegalArgumentException("A sitter még nincs jóváhagyva");}

        Dog dog = dogRepository.findById(dto.getDogId()).orElseThrow(() -> new EntityNotFoundException("Kutya nem található"));

        Owner owner = dog.getOwner();
        if (owner == null || owner.getUser() == null || owner.getUser().getUsername() == null) {throw new IllegalStateException("A kutya-gazda kapcsolat hibás");}

        if (!owner.getUser().getUsername().equals(username)) {throw new IllegalArgumentException("A kutya nem a bejelentkezett gazdához tartozik");}

        LocalDateTime start = dto.getStartTime();
        if (start.isBefore(LocalDateTime.now())) {throw new IllegalArgumentException("Múltbeli időpontra foglalás nem engedélyezett");}

        int minute = start.getMinute();
        if (minute != 0 && minute != 30) {throw new IllegalArgumentException("Csak félórás kezdés engedélyezett (:00 vagy :30)");}

        int slots = dto.getDurationSlots();
        if (slots < 1 || slots > 8) {throw new IllegalArgumentException("durationSlots 1..8 lehet");}

        LocalDateTime endExclusive = start.plusMinutes(30L * slots);

        // slot ütközés
        boolean overlap = bookingRepository.existsOverlapping(sitter.getId(), start, endExclusive);
        if (overlap) {throw new IllegalStateException("Az időpont már foglalt ebben az intervallumban");}

        Booking booking = new Booking();
        booking.setOwner(owner);
        booking.setSitter(sitter);
        booking.setDog(dog);

        booking.setStartTime(start);
        booking.setDurationSlots(slots);

        booking.setPricePerHalfHour(sitter.getPricePerHalfHour());
        booking.setTotalPrice(sitter.getPricePerHalfHour() * slots);

        booking.setStatus(BookingStatus.REQUESTED);
        booking.setCreatedAt(LocalDateTime.now());

        Booking saved = bookingRepository.save(booking);
        return toDto(saved);
    }

    private BookingDTO toDto(Booking booking) {
        BookingDTO dto = modelMapper.map(booking, BookingDTO.class);
        dto.setOwnerId(booking.getOwner().getId());
        dto.setSitterId(booking.getSitter().getId());
        dto.setDogId(booking.getDog().getId());
        return dto;
    }

    @Transactional(readOnly = true)
    public List<BookingDTO> listBookingsForSitter(String username) {
        return bookingRepository.findBySitter_User_UsernameOrderByStartTimeDesc(username)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public BookingDTO updateStatusAsSitter(String username, Long bookingId, BookingStatus newStatus) {
        Booking b = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("A foglalás nem található: " + bookingId));

        if (!b.getSitter().getUser().getUsername().equals(username)) {throw new IllegalArgumentException("Nem a userhez tartózó foglalás");}

        BookingStatus current = b.getStatus();

        if (current == BookingStatus.REQUESTED && newStatus == BookingStatus.CONFIRMED) {
            b.setStatus(BookingStatus.CONFIRMED);
        } else if (current == BookingStatus.CONFIRMED && newStatus == BookingStatus.COMPLETED) {
            b.setStatus(BookingStatus.COMPLETED);
        } else {
            throw new IllegalArgumentException("Rossz státuszváltás " + current + " -> " + newStatus);
        }

        return toDto(b);
    }

    @Transactional
    public void deleteMyBooking(String username, Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("A foglalás nem található " + bookingId));

        if (booking.getOwner() == null
                || booking.getOwner().getUser() == null
                || !username.equals(booking.getOwner().getUser().getUsername())) {
            throw new IllegalArgumentException("Not your booking");
        }

        if (booking.getStatus() == BookingStatus.COMPLETED) {
            throw new IllegalStateException("Completed foglalás nem törölhető");
        }

        bookingRepository.delete(booking);
    }

}
