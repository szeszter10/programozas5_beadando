package hu.mik.prog5.webapp.dto;


import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilitySaveDTO {

    @NotNull(message = "A nap kiválasztása kötelező")
    private DayOfWeek dayOfWeek;

    @NotNull(message = "A kezdési idő megadása kötelező")
    private LocalTime fromTime;

    @NotNull(message = "A befejezési idő megadása kötelező")
    private LocalTime toTime;
}