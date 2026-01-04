package hu.mik.prog5.webapp.dto;

import hu.mik.prog5.webapp.entity.BookingStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateBookingStatusDTO {
    @NotNull(message = "A foglalás új státuszának megadása kötelező")
    private BookingStatus status;
}