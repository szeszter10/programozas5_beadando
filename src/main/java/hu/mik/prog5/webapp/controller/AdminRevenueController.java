package hu.mik.prog5.webapp.controller;

import hu.mik.prog5.webapp.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@Tag(
        name = "Admin Bevétel API",
        description = "Admin bevétel lekérdezések SQL VIEW alapján."
)
@RestController
@RequestMapping("/api/admin/revenue")
@RequiredArgsConstructor
@ApiResponse(responseCode = "400", description = "Hibás kérés", content = @Content)
@ApiResponse(responseCode = "401", description = "Nincs bejelentkezve", content = @Content)
@ApiResponse(responseCode = "403", description = "Nincs jogosultság", content = @Content)
@ApiResponse(responseCode = "404", description = "Az erőforrás nem található", content = @Content)
public class AdminRevenueController {

    private final AdminService adminService;

    @ApiResponse(responseCode = "200",description = "Bevétel sikeresen lekérdezve", content = @Content)
    @Operation(summary = "Bevétel lekérdezése")
    @GetMapping
    public Map<String, Object> revenue(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to
    ) {
        Long revenue = adminService.revenueCompleted(from, to);

        return Map.of(
                "from", from,
                "to", to,
                "revenue", revenue
        );
    }
}
