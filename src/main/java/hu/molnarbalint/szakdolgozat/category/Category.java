package hu.molnarbalint.szakdolgozat.category;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "category")
@Getter
@Setter
@NoArgsConstructor
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "A nev megadasa kotelezo!")
    @Size(max = 100, message = "A nev maximum 100 karakter lehet!")
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Size(max = 500, message = "A leiras maximum 500 karakter lehet!")
    @Column(length = 500)
    private String description;

    @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "A szín formátuma: #RRGGBB")
    @Column(length = 7)
    private String color;

    @PositiveOrZero(message = "A havi limit nem lehet negativ!")
    @Column(precision = 12, scale = 2)
    private BigDecimal monthlyLimit;
}
