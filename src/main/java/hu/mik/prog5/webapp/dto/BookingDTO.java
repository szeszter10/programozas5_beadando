package hu.mik.prog5.webapp.dto;

import hu.mik.prog5.webapp.entity.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingDTO {
    private Long id;

    private Long ownerId;
    private Long sitterId;
    private Long dogId;

    private LocalDateTime startTime;
    private Integer durationSlots;

    private BookingStatus status;
    private Integer totalPrice;
    private LocalDateTime createdAt;
}