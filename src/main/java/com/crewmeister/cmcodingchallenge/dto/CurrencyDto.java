package com.crewmeister.cmcodingchallenge.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CurrencyDto {
    private String code;
    private String description;
}
