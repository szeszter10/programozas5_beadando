package hu.mik.prog5.webapp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DogDTO {
    private Long id;
    private Long ownerId;
    private String name;
    private Integer age;
    private String breed;
    private String health;
    private String notes;
}