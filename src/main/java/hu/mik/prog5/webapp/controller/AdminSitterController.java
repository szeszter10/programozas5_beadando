package hu.mik.prog5.webapp.controller;

import hu.mik.prog5.webapp.dto.ApproveSitterDTO;
import hu.mik.prog5.webapp.service.AdminSitterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Admin Sitters API", description = "Sitterek jóváhagyása vagy tiltása adminisztrátori jogosultsággal.")
@RestController
@RequestMapping("/api/admin/sitters")
@RequiredArgsConstructor
@RolesAllowed("ADMIN")
@ApiResponse(responseCode = "400", description = "Hibás kérés", content = @Content)
@ApiResponse(responseCode = "401", description = "Nincs bejelentkezve", content = @Content)
@ApiResponse(responseCode = "403", description = "Nincs jogosultság", content = @Content)
@ApiResponse(responseCode = "404", description = "Az erőforrás nem található", content = @Content)
public class AdminSitterController {

    private final AdminSitterService adminSitterService;

    @Operation(summary = "Sitter jóváhagyás / tiltás")
    @PutMapping("/{id}/approve")
    public void approve(@PathVariable Long id, @Valid @RequestBody ApproveSitterDTO dto) {
        adminSitterService.setApproved(id, dto.getApproved());
    }
}
