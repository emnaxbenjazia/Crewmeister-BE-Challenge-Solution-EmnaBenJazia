package com.crewmeister.cmcodingchallenge.model;

import lombok.*;
import javax.persistence.*;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(
    name = "currency_rates",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_date_currency",
        columnNames = {"rate_date", "currency_code"}
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CurrencyRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Rate date cannot be null.")
    @Column(name = "rate_date", nullable = false)
    private LocalDate date;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_code", referencedColumnName = "code", nullable = false)
    private Currency currency;

    @NotNull(message = "Conversion rate cannot be null.")
    @DecimalMin(
        value = "0.000000000001",
        message = "Conversion rate must be positive."
    )
    @Digits(integer = 12, fraction = 12)
    @Column(precision = 24, scale = 12, nullable = false)
    private BigDecimal convRate;
}
