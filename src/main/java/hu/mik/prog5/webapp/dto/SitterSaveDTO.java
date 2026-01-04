package hu.mik.prog5.webapp.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SitterSaveDTO {

    @NotBlank(message = "A név megadása kötelező")
    private String fullName;

    @NotBlank(message = "A város megadása kötelező")
    private String city;

    @NotBlank(message = "A cím megadása kötelező")
    private String address;

    @NotBlank(message = "A telefonszám megadás kötelező")
    private String phone;

    @NotBlank(message = "Az e-mail cím megadása kötelező")
    @Email(message = "Érvénytelen e-mail cím")
    private String email;

    private String bio;

    @NotNull(message = "Az óradíj megadása kötelező")
    @Min(value = 1, message = "Az óradíj nem lehet 0 vagy negatív")
    private Integer pricePerHalfHour;
}