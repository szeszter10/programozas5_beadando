package hu.mik.prog5.webapp.controller;

import hu.mik.prog5.webapp.dto.DogDTO;
import hu.mik.prog5.webapp.dto.DogSaveDTO;
import hu.mik.prog5.webapp.service.DogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dogs")
@RequiredArgsConstructor
@Tag(name = "Dogs API", description = "Gazdi saját kutyáinak kezelése")
@ApiResponse(responseCode = "400", description = "Hibás kérés", content = @Content)
@ApiResponse(responseCode = "401", description = "Nincs bejelentkezve", content = @Content)
@ApiResponse(responseCode = "403", description = "Nincs jogosultság", content = @Content)
@ApiResponse(responseCode = "404", description = "Az erőforrás nem található", content = @Content)
public class DogController {

    private final DogService dogService;

    @Operation(summary = "Bejelentkezett gazdi kutyáinak listázása")
    @ApiResponse(responseCode = "200", description = "Kutyák sikeresen lekérdezve")
    @RolesAllowed("OWNER")
    @GetMapping("/my")
    public List<DogDTO> listMyDogs(@AuthenticationPrincipal UserDetails user) {
        return dogService.listMyDogs(user.getUsername());
    }

    @Operation(summary = "Új kutya felvétele a bejelentkezett gazdihoz")
    @ApiResponse(responseCode = "201", description = "Kutya sikeresen létrehozva")
    @RolesAllowed("OWNER")
    @PostMapping("/my")
    @ResponseStatus(HttpStatus.CREATED)
    public DogDTO addMyDog(@AuthenticationPrincipal UserDetails user,
                           @Valid @RequestBody DogSaveDTO saveDto) {
        return dogService.addDog(user.getUsername(), saveDto);
    }

    @Operation(summary = "Saját kutya szerkesztése")
    @ApiResponse(responseCode = "200", description = "Kutya adatai sikeresen módosítva")
    @RolesAllowed("OWNER")
    @PutMapping("/my/{dogId}")
    public DogDTO editMyDog(@AuthenticationPrincipal UserDetails user,
                            @PathVariable Long dogId,
                            @Valid @RequestBody DogSaveDTO saveDto) {
        return dogService.editMyDog(user.getUsername(), dogId, saveDto);
    }

    @Operation(summary = "Saját kutya törlése")
    @ApiResponse(responseCode = "204", description = "Kutya sikeresen törölve")
    @RolesAllowed("OWNER")
    @DeleteMapping("/my/{dogId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMyDog(@AuthenticationPrincipal UserDetails user,
                            @PathVariable Long dogId) {
        dogService.deleteMyDog(user.getUsername(), dogId);
    }
}
