package com.crewmeister.cmcodingchallenge.provider.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ParsedCurrencyData {
    private String code;
    private String description;
}
