package hu.mik.prog5.webapp.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OwnerSaveDTO {

    @NotBlank(message = "A teljes név megadása kötelező")
    private String fullName;

    @NotBlank(message = "A város megadása kötelező")
    private String city;

    @NotBlank(message = "A cím megadása kötelező")
    private String address;

    @NotBlank(message = "A telefonszám megadása kötelező")
    private String phone;

    @NotBlank(message = "Az e-mail cím megadása kötelező")
    @Email(message = "Érvénytelen e-mail cím")
    private String email;
}