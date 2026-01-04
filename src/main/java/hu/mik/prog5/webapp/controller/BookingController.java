package hu.mik.prog5.webapp.controller;

import hu.mik.prog5.webapp.dto.BookingDTO;
import hu.mik.prog5.webapp.dto.CreateBookingDTO;
import hu.mik.prog5.webapp.dto.UpdateBookingStatusDTO;
import hu.mik.prog5.webapp.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Tag(name = "Bookings API", description = "Foglalások kezelése")
@ApiResponse(responseCode = "400", description = "Hibás kérés", content = @Content)
@ApiResponse(responseCode = "401", description = "Nincs bejelentkezve", content = @Content)
@ApiResponse(responseCode = "403", description = "Nincs jogosultság", content = @Content)
@ApiResponse(responseCode = "404", description = "Az erőforrás nem található", content = @Content)
public class BookingController {

    private final BookingService bookingService;

    // OWNER: saját foglalások
    @RolesAllowed("OWNER")
    @ApiResponse(responseCode = "200", description = "Adatok sikeresen lekérdezve")
    @Operation(summary = "Saját foglalások listázása", description = "Visszaadja a bejelentkezett gazdi foglalásait.")
    @GetMapping("/my")
    public List<BookingDTO> listMyBookings(@AuthenticationPrincipal UserDetails user) {
        return bookingService.listMyBookings(user.getUsername());
    }

    // OWNER: foglalás létrehozása
    @RolesAllowed("OWNER")
    @ApiResponse(responseCode = "201", description = "Foglalás létrehozva")
    @ApiResponse(responseCode = "409", description = "Az idősáv már foglalt")
    @Operation(summary = "Foglalás létrehozása", description = "Létrehoz egy új foglalást REQUESTED státusszal.")
    @PostMapping
    @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public BookingDTO createBooking(@AuthenticationPrincipal UserDetails user,
                                    @Valid @RequestBody CreateBookingDTO dto) {
        return bookingService.createBooking(user.getUsername(), dto);
    }
    // OWNER: foglalás törlése
    @Operation(summary = "Saját foglalás törlése / lemondása (OWNER)")
    @ApiResponse(responseCode = "204", description = "Foglalás törölve")
    @RolesAllowed("OWNER")
    @DeleteMapping("/my/{id}")
    @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
    public void deleteMyBooking(@AuthenticationPrincipal UserDetails user,
                                @PathVariable Long id) {
        bookingService.deleteMyBooking(user.getUsername(), id);
    }

    // SITTER: hozzá tartozó foglalások listázása
    @ApiResponse(responseCode = "200", description = "Adatok sikeresen lekérdezve")
    @Operation(summary = "Bejövő foglalások sitterrknél")
    @RolesAllowed("SITTER")
    @GetMapping("/sitter")
    public List<BookingDTO> listBookingsForSitter(@AuthenticationPrincipal UserDetails user) {
        return bookingService.listBookingsForSitter(user.getUsername());
    }

    // SITTER: foglalás státusz módosítás
    @ApiResponse(responseCode = "200", description = "Státusz frissítve")
    @Operation(summary = "Foglalás státusz váltás ")
    @RolesAllowed({"SITTER", "ADMIN"})
    @PutMapping("/{id}/status")
    public BookingDTO updateStatus(@AuthenticationPrincipal UserDetails user,
                                   @PathVariable Long id,
                                   @Valid @RequestBody UpdateBookingStatusDTO dto) {
        return bookingService.updateStatusAsSitter(user.getUsername(), id, dto.getStatus());
    }

}
