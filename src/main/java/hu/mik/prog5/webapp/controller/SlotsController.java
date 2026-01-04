package hu.mik.prog5.webapp.controller;

import hu.mik.prog5.webapp.dto.TimeSlotDTO;
import hu.mik.prog5.webapp.service.AvailabilityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Slots API", description = "Sitter napi félórás idősávjai (foglalható / nem foglalható).")
@RestController
@RequestMapping("/api/sitters")
@RequiredArgsConstructor
@ApiResponse(responseCode = "400", description = "Hibás kérés", content = @Content)
@ApiResponse(responseCode = "401", description = "Nincs bejelentkezve", content = @Content)
@ApiResponse(responseCode = "403", description = "Nincs jogosultság", content = @Content)
@ApiResponse(responseCode = "404", description = "Az erőforrás nem található", content = @Content)
public class SlotsController {

    private final AvailabilityService availabilityService;

    @Operation(
            summary = "Foglalható idősávok lekérése adott napra",
            description = "Visszaadja a sitter adott napi félórás idősávjait, és jelzi hogy foglalható-e."
    )
    @ApiResponse(responseCode = "200", description = "Idősávok sikeresen lekérdezve")
    @GetMapping("/{sitterId}/slots")
    public List<TimeSlotDTO> getSlots(@PathVariable Long sitterId,
                                      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return availabilityService.getSlotsForDate(sitterId, date);
    }
}
