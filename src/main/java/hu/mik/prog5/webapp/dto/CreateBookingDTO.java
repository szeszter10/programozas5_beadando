package hu.mik.prog5.webapp.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateBookingDTO {

    @NotNull(message = "A sitter kiválasztása kötelező")
    private Long sitterId;

    @NotNull(message = "A kutya kiválasztása kötelező")
    private Long dogId;

    @NotNull(message = "A foglalás kezdési ideje kötelező")
    private LocalDateTime startTime;

    @NotNull(message = "Az időtartam megadása kötelező")
    @Min(value = 1, message = "Az időtartam minimum 1 félóra lehet")
    @Max(value = 8, message = "Az időtartam maximum 8 félóra lehet")
    private Integer durationSlots;
}