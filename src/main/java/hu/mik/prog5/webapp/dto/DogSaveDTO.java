package hu.mik.prog5.webapp.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DogSaveDTO {

    @NotBlank(message = "A kutya neve kötelező")
    private String name;

    @NotNull(message = "A kutya születési dátuma kötelező")
    @Min(value = 0, message = "Minimum 0, ha még nincs egy éves")
    @Max(value = 25, message = "Maximum 25")
    private Integer age;

    @NotBlank(message = "A kutya fajtája kötelező")
    private String breed;

    private String health;

    private String notes;
}