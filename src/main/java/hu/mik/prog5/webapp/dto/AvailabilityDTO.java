package hu.mik.prog5.webapp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityDTO {
    private Long id;
    private Long sitterId;
    private DayOfWeek dayOfWeek;
    private LocalTime fromTime;
    private LocalTime toTime;
}