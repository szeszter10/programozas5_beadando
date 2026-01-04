package hu.mik.prog5.webapp.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApproveSitterDTO {
    @NotNull(message = "Státusz nem lehet üres")
    private Boolean approved;
}
