package hu.mik.prog5.webapp.controller;

import hu.mik.prog5.webapp.dto.AvailabilityDTO;
import hu.mik.prog5.webapp.dto.AvailabilitySaveDTO;
import hu.mik.prog5.webapp.service.SitterAvailabilityService;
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

@Tag(name = "Sitter Időpontok API", description = "Sitter heti időontjainak kezelése.")
@RestController
@RequestMapping("/api/sitter/availability")
@RequiredArgsConstructor
@RolesAllowed("SITTER")
@ApiResponse(responseCode = "400", description = "Hibás kérés", content = @Content)
@ApiResponse(responseCode = "401", description = "Nincs bejelentkezve", content = @Content)
@ApiResponse(responseCode = "403", description = "Nincs jogosultság", content = @Content)
@ApiResponse(responseCode = "404", description = "Az erőforrás nem található", content = @Content)
public class SitterAvailabilityController {

    private final SitterAvailabilityService sitterAvailabilityService;

    @Operation(summary = "Saját heti szabályok listája")
    @ApiResponse(responseCode = "200", description = "Adatok sikeresen lekérdezve")
    @GetMapping
    public List<AvailabilityDTO> listMyAvailability(@AuthenticationPrincipal UserDetails user) {
        return sitterAvailabilityService.listMyAvailability(user.getUsername());
    }

    @Operation(summary = "Új időpont felvétele")
    @ApiResponse(responseCode = "201", description = "Időpont sikeresen létrehozva")
    @PostMapping
    @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public AvailabilityDTO addAvailability(@AuthenticationPrincipal UserDetails user,
                                           @Valid @RequestBody AvailabilitySaveDTO dto) {
        return sitterAvailabilityService.addAvailability(user.getUsername(), dto);
    }

    @Operation(summary = "Időpont törlése")
    @ApiResponse(responseCode = "204", description = "Időpont sikeresen törölve")
    @DeleteMapping("/{id}")
    @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
    public void deleteAvailability(@AuthenticationPrincipal UserDetails user,
                                   @PathVariable Long id) {
        sitterAvailabilityService.deleteAvailability(user.getUsername(), id);
    }
}
