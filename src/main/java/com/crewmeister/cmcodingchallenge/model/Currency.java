package com.crewmeister.cmcodingchallenge.model;

import lombok.*;
import javax.persistence.*;
import javax.validation.constraints.*;

@Entity
@Table(name = "currencies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Currency {

    @Id
    @Column(length = 3)
    @Pattern(regexp = "^[A-Z]{3}$", message = "Currency code must be a 3-letter ISO code.")
    private String code;

    @NotBlank(message = "Description cannot be blank.")
    @Column(nullable = false)
    private String description;
}
